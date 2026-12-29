"use strict";

const API_BASE_URL = (window.SCHOOL_API_BASE_URL || "http://localhost:8080").replace(/\/+$/, "");
const output = document.getElementById("api-output");
const snapshotOutput = document.getElementById("snapshot-output");
const appStatus = document.getElementById("app-status");
const appStatusMessage = document.getElementById("app-status-message");
const apiResponseTab = document.getElementById("tab-api-console");
const tabButtons = Array.from(document.querySelectorAll('[role="tab"]'));
const tabPanels = tabButtons.map((tab) => document.getElementById(tab.getAttribute("aria-controls")));
const layout = document.querySelector(".layout");
const loginPanel = document.getElementById("login-panel");
const authenticatedContent = document.getElementById("authenticated-content");
const userSession = document.getElementById("user-session");
const signedInUser = document.getElementById("signed-in-user");
const session = { accessToken: null, expiresAt: 0 };

function activateTab(selectedTab, moveFocus = false) {
  const selectedPanelId = selectedTab.getAttribute("aria-controls");

  tabButtons.forEach((tab) => {
    const isSelected = tab === selectedTab;
    tab.setAttribute("aria-selected", String(isSelected));
    tab.tabIndex = isSelected ? 0 : -1;
  });
  tabPanels.forEach((panel) => {
    panel.hidden = panel.id !== selectedPanelId;
  });
  layout.classList.toggle("api-only", selectedPanelId === "api-console");

  if (moveFocus) {
    selectedTab.focus();
  }
}

function setAppStatus(message, type = "pending") {
  appStatus.hidden = !message;
  appStatus.className = `status-banner ${type}`;
  appStatusMessage.textContent = message;
  document.getElementById("show-api-response").hidden = type !== "error";
  document.getElementById("connection-status").textContent = message;
}

tabButtons.forEach((tab, index) => {
  tab.addEventListener("click", () => activateTab(tab));
  tab.addEventListener("keydown", (event) => {
    let nextIndex;
    if (event.key === "ArrowRight") {
      nextIndex = (index + 1) % tabButtons.length;
    } else if (event.key === "ArrowLeft") {
      nextIndex = (index - 1 + tabButtons.length) % tabButtons.length;
    } else if (event.key === "Home") {
      nextIndex = 0;
    } else if (event.key === "End") {
      nextIndex = tabButtons.length - 1;
    } else {
      return;
    }

    event.preventDefault();
    activateTab(tabButtons[nextIndex], true);
  });
});

document.getElementById("show-api-response").addEventListener("click", () => {
  authenticatedContent.hidden = false;
  activateTab(apiResponseTab);
});

document.querySelectorAll("form").forEach((form) => {
  form.addEventListener("invalid", (event) => {
    const field = event.target;
    const label = field.labels && field.labels.length
      ? field.labels[0].textContent.trim()
      : field.name;
    const message = `${label}: ${field.validationMessage}`;
    setAppStatus(message, "error");
    output.textContent = `Form validation failed\n${message}\nNo API request was sent.`;
  }, true);
});

function formValues(form) {
  return Object.fromEntries(new FormData(form).entries());
}

function setStudentId(studentId) {
  document.querySelectorAll("[data-student-id]").forEach((input) => {
    input.value = studentId;
  });
  document.getElementById("snapshot-student-id").value = studentId;
}

function displayResult(title, method, path, requestBody, status, responseBody) {
  const request = requestBody === undefined
    ? `${method} ${path}`
    : `${method} ${path}\n\n${JSON.stringify(requestBody, null, 2)}`;
  const correlationId = status.correlationId || "unavailable";
  const requestDetails = `${request}\nX-Correlation-ID: ${correlationId}`;
  output.textContent = [
    title,
    `HTTP ${status.status}`,
    `Correlation ID: ${correlationId}`,
    "",
    "REQUEST",
    requestDetails,
    "",
    "RESPONSE",
    JSON.stringify(responseBody, null, 2)
  ].join("\n");
}

function clearSession() {
  session.accessToken = null;
  session.expiresAt = 0;
  loginPanel.hidden = false;
  authenticatedContent.hidden = true;
  userSession.hidden = true;
  document.querySelectorAll("form").forEach((form) => {
    if (form.id !== "login-form") {
      form.reset();
    }
  });
}

function showSession(user) {
  loginPanel.hidden = true;
  authenticatedContent.hidden = false;
  userSession.hidden = false;
  signedInUser.textContent = `${user.email} · ${user.roles.join(", ") || "USER"}`;
}

function gatewayApiUrl(path) {
  if (!path.startsWith("/api/v1/")) {
    throw new Error("Browser API requests must use the gateway's /api/v1 routes.");
  }
  return `${API_BASE_URL}${path}`;
}

async function apiRequest(title, method, path, requestBody, headers = {}) {
  const isLoginRequest = path === "/api/v1/auth/login";
  if (!isLoginRequest && (!session.accessToken || Date.now() >= session.expiresAt)) {
    clearSession();
    throw new Error("Your session has expired. Sign in again.");
  }

  setAppStatus(`${title}: sending request...`, "pending");
  const correlationId = window.crypto && typeof window.crypto.randomUUID === "function"
    ? window.crypto.randomUUID()
    : `web-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
  const options = {
    method,
    headers: { ...headers, "X-Correlation-ID": correlationId }
  };
  if (!isLoginRequest) {
    options.headers.Authorization = `Bearer ${session.accessToken}`;
  }
  if (requestBody !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(requestBody);
  }
  let response;
  let responseBody;
  try {
    response = await fetch(gatewayApiUrl(path), options);
    const text = await response.text();
    try {
      responseBody = text ? JSON.parse(text) : null;
    } catch {
      responseBody = text;
    }
  } catch (error) {
    responseBody = {
      message: error.message,
      hint: `Confirm that the API gateway is running at ${API_BASE_URL} and allows this frontend origin.`
    };
    const safeRequestBody = path === "/api/v1/auth/login" && requestBody
      ? { ...requestBody, password: "[REDACTED]" }
      : requestBody;
    displayResult(title, method, path, safeRequestBody, {
      status: "network error",
      correlationId
    }, responseBody);
    setAppStatus(`${title} failed: ${error.message} (request ${correlationId})`, "error");
    throw error;
  }
  const responseCorrelationId = response.headers.get("X-Correlation-ID") || correlationId;
  const safeRequestBody = isLoginRequest && requestBody
    ? { ...requestBody, password: "[REDACTED]" }
    : requestBody;
  const safeResponseBody = isLoginRequest && responseBody && typeof responseBody === "object"
    ? { ...responseBody, accessToken: "[REDACTED]" }
    : responseBody;
  displayResult(title, method, path, safeRequestBody, {
    status: response.status,
    correlationId: responseCorrelationId
  }, safeResponseBody);
  if (!response.ok) {
    if (response.status === 401 && session.accessToken) {
      clearSession();
    }
    const message = responseBody && responseBody.message
      ? responseBody.message
      : `Request failed with HTTP ${response.status}`;
    setAppStatus(
      `${title} failed (HTTP ${response.status}): ${message} (request ${responseCorrelationId})`,
      "error");
    throw new Error(message);
  }
  setAppStatus(`${title} completed successfully (HTTP ${response.status}).`, "success");
  return responseBody;
}

document.getElementById("login-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const button = form.querySelector('button[type="submit"]');
  const credentials = formValues(form);
  button.disabled = true;
  try {
    const result = await apiRequest("Sign in", "POST", "/api/v1/auth/login", credentials);
    if (!result.accessToken || !Number.isFinite(result.expiresInSeconds) || !Array.isArray(result.roles)) {
      throw new Error("The login response is missing required session details.");
    }
    session.accessToken = result.accessToken;
    session.expiresAt = Date.now() + result.expiresInSeconds * 1000;
    showSession(result);
    form.reset();
    setAppStatus(`Signed in as ${result.email}.`, "success");
  } catch (error) {
    setAppStatus(error.message, "error");
  } finally {
    button.disabled = false;
  }
});

document.getElementById("logout-button").addEventListener("click", () => {
  clearSession();
  setAppStatus("Signed out. Sign in to continue.", "pending");
});

function bindForm(id, handler) {
  const form = document.getElementById(id);
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    try {
      await handler(formValues(form));
    } catch (error) {
      setAppStatus(error.message, "error");
    } finally {
      button.disabled = false;
    }
  });
}

document.getElementById("registration-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const button = form.querySelector('button[type="submit"]');
  const values = formValues(form);
  setAppStatus("Create student application: submitting...", "pending");
  const request = {
    academicYear: values.academicYear,
    student: {
      firstName: values.firstName,
      lastName: values.lastName,
      dateOfBirth: values.dateOfBirth
    },
    guardians: [{
      name: values.guardianName,
      relationship: values.relationship,
      phone: values.phone,
      email: values.email
    }]
  };
  button.disabled = true;
  try {
    const response = await apiRequest(
      "Create student application",
      "POST",
      "/api/v1/admissions/students",
      request,
      {
        "Idempotency-Key": window.crypto && typeof window.crypto.randomUUID === "function"
          ? window.crypto.randomUUID()
          : `reg-${Date.now()}`
      }
    );
    setStudentId(response.studentId);
    setAppStatus(
      `Created application ${response.applicationId}; student ID copied to related forms.`,
      "success");
  } catch (error) {
    setAppStatus(error.message, "error");
  } finally {
    button.disabled = false;
  }
});

document.getElementById("load-slots").addEventListener("click", async () => {
  try {
    const slots = await apiRequest("Load exam slots", "GET", "/api/v1/exams/slots");
    const select = document.getElementById("slot-select");
    select.replaceChildren(new Option("Choose a slot", ""));
    slots.forEach((slot) => {
      const option = new Option(
        `${slot.slotId} · ${slot.examDate} ${slot.startTime} · ${slot.mode} · ${slot.bookedCount}/${slot.maxCapacity}`,
        slot.slotId
      );
      select.add(option);
    });
  } catch (error) {
    setAppStatus(error.message, "error");
  }
});

bindForm("booking-form", async (values) => {
  const response = await apiRequest("Book exam slot", "POST", "/api/v1/exams/bookings", {
    studentId: values.studentId,
    academicYear: values.academicYear,
    slotId: values.slotId
  });
  document.getElementById("attempt-id").value = response.attemptId;
  setAppStatus(`Exam booked. Attempt ID ${response.attemptId} copied to evaluation form.`, "success");
});

bindForm("evaluation-form", async (values) => {
  const attemptId = encodeURIComponent(values.attemptId);
  const response = await apiRequest(
    "Evaluate entrance exam and trigger placement",
    "POST",
    `/api/v1/exams/${attemptId}/evaluate`,
    { score: Number(values.score), maxScore: Number(values.maxScore) }
  );
  setAppStatus(
    `Evaluation complete: Grade ${response.gradeTier}. Placement and fee ledger were created.`,
    "success");
});

document.getElementById("load-stops").addEventListener("click", async () => {
  try {
    const stops = await apiRequest("Load transport stops", "GET", "/api/v1/transport/stops");
    const select = document.getElementById("stop-select");
    select.replaceChildren(new Option("Choose a pickup stop", ""));
    stops.forEach((stop) => {
      select.add(new Option(`${stop.stopId} · ${stop.name} · ${stop.vehicleId}`, stop.stopId));
    });
  } catch (error) {
    setAppStatus(error.message, "error");
  }
});

bindForm("pickup-form", async (values) => {
  const studentId = encodeURIComponent(values.studentId);
  await apiRequest(
    "Update student pickup assignment",
    "PUT",
    `/api/v1/transport/students/${studentId}/pickup`,
    {
      homeAddress: values.homeAddress,
      stopId: values.stopId,
      effectiveFrom: values.effectiveFrom
    }
  );
});

bindForm("session-form", async (values) => {
  await apiRequest("Publish class session", "POST", "/api/v1/academic/sessions", {
    sectionId: values.sectionId,
    subject: values.subject,
    teacherId: values.teacherId,
    date: values.date,
    startTime: values.startTime,
    deliveryMode: values.deliveryMode,
    meetingUrl: values.meetingUrl || null,
    classroom: values.classroom || null,
    teacherAttendance: values.teacherAttendance
  });
});

bindForm("homework-form", async (values) => {
  await apiRequest("Publish section homework", "POST", "/api/v1/academic/homework", {
    sectionId: values.sectionId,
    subject: values.subject,
    title: values.title,
    dueDate: values.dueDate,
    attachmentLinks: []
  });
});

bindForm("dashboard-form", async (values) => {
  const query = new URLSearchParams({ section_id: values.sectionId, month: values.month });
  await apiRequest(
    "Read monthly academic dashboard",
    "GET",
    `/api/v1/dashboard/monthly?${query.toString()}`
  );
});

bindForm("mark-form", async (values) => {
  const studentId = encodeURIComponent(values.studentId);
  await apiRequest(
    "Add student exam marks",
    "POST",
    `/api/v1/students/${studentId}/progress-card/marks`,
    {
      examName: values.examName,
      academicYear: values.academicYear,
      subject: values.subject,
      examDate: values.examDate,
      marksObtained: Number(values.marksObtained),
      maxMarks: Number(values.maxMarks)
    }
  );
});

bindForm("note-form", async (values) => {
  const studentId = encodeURIComponent(values.studentId);
  await apiRequest(
    "Add teacher improvement note",
    "POST",
    `/api/v1/students/${studentId}/progress-card/notes`,
    {
      examId: values.examId,
      subjectId: values.subjectId,
      observation: values.observation,
      actionPlan: values.actionPlan
    }
  );
});

bindForm("progress-form", async (values) => {
  const studentId = encodeURIComponent(values.studentId);
  await apiRequest(
    "Read student progress card",
    "GET",
    `/api/v1/students/${studentId}/progress-card`
  );
});

document.getElementById("load-snapshot").addEventListener("click", async () => {
  const studentId = document.getElementById("snapshot-student-id").value.trim();
  if (!studentId) {
    snapshotOutput.textContent = "Enter or create a student ID first.";
    return;
  }
  const id = encodeURIComponent(studentId);
  const paths = {
    student: `/api/v1/admissions/students/${id}`,
    enrollment: `/api/v1/enrollments/${id}`,
    feeLedger: `/api/v1/fees/ledgers/${id}`,
    pickup: `/api/v1/transport/students/${id}/pickup`,
    progressCard: `/api/v1/students/${id}/progress-card`
  };
  const result = {};
  for (const [name, path] of Object.entries(paths)) {
    try {
      result[name] = await apiRequest(`Student snapshot: ${name}`, "GET", path);
    } catch (error) {
      result[name] = { error: error.message };
    }
  }
  snapshotOutput.textContent = JSON.stringify(result, null, 2);
});

document.getElementById("clear-output").addEventListener("click", () => {
  output.textContent = "Console cleared.";
});

const today = new Date();
const localToday = new Date(today.getTime() - today.getTimezoneOffset() * 60000)
  .toISOString()
  .slice(0, 10);
document.getElementById("effective-from").value = localToday;
document.querySelector('#dashboard-form input[name="month"]').value = localToday.slice(0, 7);
document.querySelector('#session-form input[name="date"]').value = localToday;
document.querySelector('#homework-form input[name="dueDate"]').value = localToday;
document.querySelector('#mark-form input[name="examDate"]').value = localToday;
