"use strict";

const byId = (id) => document.getElementById(id);
const number = new Intl.NumberFormat("ru");
const taskNumbers = [1, 2, 3];
const groupForm = byId("createGroup");
const studentForm = byId("createStudent");
const filterForm = byId("studentFilter");

let groups = [];
let students = [];
let studentsLoaded = false;
let mutationInProgress = false;

async function request(path, method = "GET", data) {
  const options = { method, headers: { Accept: "application/json" } };
  if (data !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(data);
  }
  const response = await fetch(path, options);
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    const detail = body?.detail || body?.message;
    throw new Error(typeof detail === "string" && detail.trim() ? detail : "HTTP " + response.status);
  }
  if (method === "GET") return response.json();
}

function showFeedback(message, error = false) {
  const output = byId("feedback");
  const section = byId("view-" + currentSection().slice(1));
  section.querySelector(".page-top").after(output);
  output.textContent = message;
  output.classList.toggle("feedback-error", error);
  output.hidden = !message;
}

function element(tag, value, className) {
  const node = document.createElement(tag);
  if (value !== undefined) node.textContent = value;
  if (className) node.className = className;
  return node;
}

function tableMessage(tbody, columns, message) {
  const row = element("tr");
  const cell = element("td", message, "empty");
  cell.colSpan = columns;
  row.append(cell);
  tbody.replaceChildren(row);
}

function button(label, className) {
  const control = element("button", label, className);
  control.type = "button";
  return control;
}

function studentUrl(groupId) {
  const url = new URL(location.pathname, location.href);
  if (groupId) url.searchParams.set("groupId", groupId);
  url.hash = "students";
  return url.pathname + url.search + url.hash;
}

async function loadSummary() {
  const note = byId("summaryState");
  try {
    const summary = await request("/api/summary");
    for (const field of ["groupCount", "studentCount", "completedTasks", "possibleTasks"]) {
      if (!Number.isFinite(summary[field])) throw new Error("неполный ответ API");
    }
    for (const field of ["groupCount", "studentCount", "completedTasks", "possibleTasks"]) {
      byId(field).textContent = number.format(summary[field]);
    }
    const progress = byId("taskProgress");
    progress.max = Math.max(1, summary.possibleTasks);
    progress.value = summary.completedTasks;
    note.textContent = summary.possibleTasks > 0
      ? number.format(Math.round(summary.completedTasks / summary.possibleTasks * 1000) / 10) + "% отметок сдано"
      : "Отметок для подсчёта пока нет.";
  } catch (error) {
    note.textContent = "Не удалось загрузить статистику (" + error.message + ").";
  }
}

function updateGroupOptions() {
  const options = groups.map((group) => new Option(group.groupName, String(group.groupId)));
  const selector = byId("studentGroup");
  const selected = selector.value;
  selector.replaceChildren(new Option("Выберите группу", ""), ...options);
  selector.value = groups.some((group) => String(group.groupId) === selected) ? selected : "";
  byId("filterGroup").replaceChildren(
    new Option("Все группы", ""), ...options.map((option) => option.cloneNode(true))
  );
  byId("studentFields").disabled = groups.length === 0;
  byId("studentFormNote").textContent = groups.length ? "" : "Сначала создайте учебную группу.";
  applyFilterFromUrl();
}

function renderGroups() {
  const tbody = byId("groupRows");
  if (!groups.length) {
    tableMessage(tbody, 4, "Групп пока нет. Создайте первую с помощью формы выше.");
    return;
  }
  const rows = groups.map((group) => {
    const row = element("tr");
    row.append(
      element("td", group.groupName, "name-cell"),
      element("td", group.courseNumber),
      element("td", group.studentsCount, "num")
    );
    const actions = element("td", undefined, "row-actions");
    const link = element("a", "Студенты", "text-action");
    link.href = studentUrl(group.groupId);
    const remove = button("Удалить", "text-action danger");
    remove.disabled = group.studentsCount > 0;
    remove.setAttribute("aria-label", "Удалить группу " + group.groupName);
    if (remove.disabled) remove.title = "Удалить можно только пустую группу";
    remove.addEventListener("click", () => {
      if (confirm("Удалить группу «" + group.groupName + "»?")) {
        mutate(remove, () => request("/api/groups/" + encodeURIComponent(group.groupId), "DELETE"),
          "Группа удалена.");
      }
    });
    actions.append(link, remove);
    row.append(actions);
    return row;
  });
  tbody.replaceChildren(...rows);
}

async function loadGroups() {
  try {
    const received = await request("/api/groups");
    if (!Array.isArray(received)) throw new Error("ожидался список групп");
    groups = received;
    renderGroups();
    updateGroupOptions();
  } catch (error) {
    tableMessage(byId("groupRows"), 4, "Не удалось загрузить группы (" + error.message + ").");
    if (!groups.length) byId("studentFormNote").textContent = "Список групп недоступен.";
  }
}

function statusCell(student, task, editable) {
  const cell = element("td");
  const done = student.tasks?.[task] === true;
  const label = done ? "Сдано" : "Не сдано";
  const className = "task-state " + (done ? "task-done" : "task-pending");
  if (!editable) {
    cell.append(element("span", label, className));
    return cell;
  }
  const control = button(label, className);
  control.setAttribute("aria-pressed", String(done));
  control.setAttribute("aria-label", "Задача " + task + ", " + student.fullName);
  control.addEventListener("click", () => {
    const path = "/api/students/" + encodeURIComponent(student.studentId) + "/tasks/" + task;
    mutate(control, () => request(path, "PUT", { status: !done }), "Отметка обновлена.");
  });
  cell.append(control);
  return cell;
}

function renderStudents() {
  if (!studentsLoaded) return;
  const overviewRows = byId("overviewRows");
  const studentRows = byId("studentRows");
  const params = new URLSearchParams(location.search);
  const groupId = params.get("groupId");
  const query = (params.get("name") || "").trim().toLocaleLowerCase("ru");
  const visible = students.filter((student) =>
    (!groupId || String(student.groupId) === groupId) && student.fullName.toLocaleLowerCase("ru").includes(query)
  );
  const groupNames = new Map(groups.map((group) => [group.groupId, group.groupName]));

  if (students.length) {
    const rows = students.slice(0, 5).map((student) => {
      const row = element("tr");
      row.append(element("td", student.fullName, "name-cell"), ...taskNumbers.map((task) => statusCell(student, task, false)));
      return row;
    });
    overviewRows.replaceChildren(...rows);
  } else {
    tableMessage(overviewRows, 4, "Ведомость появится после добавления студентов.");
  }

  if (!visible.length) {
    tableMessage(studentRows, 6, students.length ? "По заданным фильтрам студенты не найдены." : "Студентов пока нет.");
    return;
  }
  studentRows.replaceChildren(...visible.map((student) => {
    const row = element("tr");
    row.append(
      element("td", student.fullName, "name-cell"),
      element("td", groupNames.get(student.groupId) ?? "Группа " + student.groupId),
      ...taskNumbers.map((task) => statusCell(student, task, true))
    );
    const action = element("td");
    const remove = button("Удалить", "text-action danger");
    remove.setAttribute("aria-label", "Удалить студента " + student.fullName);
    remove.addEventListener("click", () => {
      if (confirm("Удалить запись о студенте «" + student.fullName + "»?")) {
        mutate(remove, () => request("/api/students/" + encodeURIComponent(student.studentId), "DELETE"),
          "Студент удалён.");
      }
    });
    action.append(remove);
    row.append(action);
    return row;
  }));
}

async function loadStudents() {
  try {
    const received = await request("/api/students");
    if (!Array.isArray(received)) throw new Error("ожидался список студентов");
    students = received;
    studentsLoaded = true;
    renderStudents();
  } catch (error) {
    studentsLoaded = false;
    const message = "Не удалось загрузить студентов (" + error.message + ").";
    tableMessage(byId("studentRows"), 6, message);
    tableMessage(byId("overviewRows"), 4, message);
  }
}

async function refresh() {
  await Promise.all([loadSummary(), loadGroups(), loadStudents()]);
}

async function mutate(control, action, success, form) {
  if (mutationInProgress) return;
  mutationInProgress = true;
  control.disabled = true;
  control.setAttribute("aria-busy", "true");
  showFeedback("");
  try {
    await action();
    form?.reset();
    await refresh();
    showFeedback(success);
  } catch (error) {
    showFeedback("Не удалось сохранить изменение (" + error.message + ").", true);
  } finally {
    control.removeAttribute("aria-busy");
    control.disabled = false;
    mutationInProgress = false;
  }
}

groupForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const data = new FormData(groupForm);
  const groupName = data.get("groupName").trim();
  if (!groupName) {
    showFeedback("Введите название группы.", true);
    return;
  }
  mutate(event.submitter || groupForm.querySelector("button"), () => request("/api/groups", "POST", {
    groupName, courseNumber: Number(data.get("courseNumber"))
  }), "Группа создана.", groupForm);
});

studentForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const data = new FormData(studentForm);
  const fullName = data.get("fullName").trim();
  if (!fullName) {
    showFeedback("Введите ФИО студента.", true);
    return;
  }
  mutate(event.submitter || studentForm.querySelector("button"), () => request("/api/students", "POST", {
    fullName, groupId: Number(data.get("groupId"))
  }), "Студент добавлен.", studentForm);
});

function applyFilterFromUrl() {
  const params = new URLSearchParams(location.search);
  const group = params.get("groupId") || "";
  byId("filterGroup").value = group;
  if (byId("filterGroup").selectedIndex < 0) byId("filterGroup").value = "";
  byId("searchName").value = params.get("name") || "";
  renderStudents();
}

filterForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const data = new FormData(filterForm);
  const url = new URL(studentUrl(data.get("groupId")), location.href);
  const name = data.get("name").trim();
  if (name) url.searchParams.set("name", name);
  history.pushState(null, "", url);
  applyFilterFromUrl();
});

byId("resetFilter").href = studentUrl();
byId("resetFilter").addEventListener("click", (event) => {
  event.preventDefault();
  history.pushState(null, "", studentUrl());
  applyFilterFromUrl();
});

function currentSection() {
  return ["#students", "#groups"].includes(location.hash) ? location.hash : "#overview";
}

function setCurrentSection() {
  const current = currentSection();
  for (const link of document.querySelectorAll("nav a")) {
    if (link.hash === current) link.setAttribute("aria-current", "page");
    else link.removeAttribute("aria-current");
  }
  byId("feedback").hidden = true;
}

window.addEventListener("hashchange", setCurrentSection);
window.addEventListener("popstate", () => {
  setCurrentSection();
  applyFilterFromUrl();
});
byId("groupFields").disabled = false;
applyFilterFromUrl();
setCurrentSection();
refresh();

