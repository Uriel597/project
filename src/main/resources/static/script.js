const dayHeader = document.getElementById("dayHeader");
const calendarBody = document.getElementById("calendar-body");
const monthList = ["01月", "02月", "03月", "04月", "05月", "06月", "07月", "08月", "09月", "10月", "11月", "12月"];
const eventList = document.getElementById("eventList");

const API_EVENTS_URL = "/api/events";
const API_STUDENTS_URL = "/api/students";
const API_LOANS_URL = "/api/laptop-loans";

const periodEvents = [
  { title: "前期授業開始", start: new Date(2026, 3, 13), end: new Date(2026, 3, 13), type: "event" },
  { title: "1年合宿", start: new Date(2026, 3, 16), end: new Date(2026, 3, 17), type: "holiday" },
  { title: "昭和の日", start: new Date(2026, 3, 29), end: new Date(2026, 3, 29), type: "holiday" },
  { title: "休み", start: new Date(2026, 4, 4), end: new Date(2026, 4, 5), type: "holiday" },
  { title: "サーティファい情報処理3級", start: new Date(2026, 4, 29), end: new Date(2026, 4, 29), type: "test" },
  { title: "球技大会", start: new Date(2026, 5, 2), end: new Date(2026, 5, 5), type: "event" },
  { title: "球技大会", start: new Date(2026, 5, 9), end: new Date(2026, 5, 12), type: "event" },
  { title: "サーティファい情報処理2級1部", start: new Date(2026, 5, 26), end: new Date(2026, 5, 26), type: "test" },
  { title: "夏休み", start: new Date(2026, 6, 13), end: new Date(2026, 7, 30), type: "holiday" },
  { title: "ボウリング大会", start: new Date(2026, 7, 27), end: new Date(2026, 7, 28), type: "event" },
  { title: "休み", start: new Date(2026, 8, 21), end: new Date(2026, 8, 23), type: "holiday" },
  { title: "前期末試験", start: new Date(2026, 8, 24), end: new Date(2026, 8, 25), type: "test" },
  { title: "就職集中講座", start: new Date(2026, 9, 7), end: new Date(2026, 9, 7), type: "holiday" },
  { title: "理工祭（準備）", start: new Date(2026, 9, 22), end: new Date(2026, 9, 23), type: "event" },
  { title: "理工祭（本祭）", start: new Date(2026, 9, 24), end: new Date(2026, 9, 25), type: "event" },
  { title: "休み", start: new Date(2026, 9, 27), end: new Date(2026, 10, 3), type: "holiday" },
  { title: "スポーツ大会", start: new Date(2026, 11, 1), end: new Date(2026, 11, 1), type: "event" },
  { title: "冬休み", start: new Date(2026, 11, 21), end: new Date(2027, 0, 4), type: "holiday" },
  { title: "成人の日", start: new Date(2027, 0, 11), end: new Date(2027, 0, 11), type: "holiday" },
  { title: "建国記念日", start: new Date(2027, 1, 11), end: new Date(2027, 1, 11), type: "holiday" },
  { title: "期末試験", start: new Date(2027, 1, 16), end: new Date(2027, 1, 17), type: "test" },
  { title: "休み", start: new Date(2027, 1, 18), end: new Date(2027, 2, 30), type: "holiday" },
  { title: "オリエンテーション", start: new Date(2027, 2, 31), end: new Date(2027, 2, 31), type: "event" }
];

let cachedEvents = [...periodEvents];

const thisDate = new Date();
let thisYear = thisDate.getFullYear();
let thisMonth = thisDate.getMonth();

function parseLocalDate(dateString) {
  const [year, month, day] = dateString.split("-").map(Number);
  return new Date(year, month - 1, day);
}

function normalizeBackendEvent(ev) {
  return {
    title: ev.title,
    start: parseLocalDate(ev.startDate),
    end: parseLocalDate(ev.endDate),
    type: ev.category
  };
}

async function fetchBackendEvents() {
  try {
    const response = await fetch(API_EVENTS_URL);
    if (!response.ok) {
      throw new Error("Failed to fetch events");
    }
    const dbEvents = await response.json();
    const mappedDbEvents = dbEvents.map(normalizeBackendEvent);
    cachedEvents = [...periodEvents, ...mappedDbEvents];
  } catch (error) {
    console.error("Error loading events from backend:", error);
    cachedEvents = [...periodEvents];
  }
}

function generateCalendar() {
  const start = new Date(thisYear, thisMonth, 1);
  const startDay = start.getDay();
  dayHeader.textContent = thisYear + "年 " + monthList[thisMonth];

  const lastDayOfMonth = new Date(thisYear, thisMonth + 1, 0).getDate();

  let date = 1;
  for (let i = 0; i < 6; i++) {
    const row = document.createElement("tr");
    for (let j = 0; j < 7; j++) {
      if (date > lastDayOfMonth) break;
      if (i === 0 && j < startDay) {
        const cell = document.createElement("td");
        cell.textContent = "";
        cell.id = "blank";
        row.append(cell);
      } else {
        const cell = document.createElement("td");
        cell.textContent = date;
        cell.id = String(date);

        if (
          thisDate.getFullYear() === thisYear &&
          thisDate.getMonth() === thisMonth &&
          thisDate.getDate() === date
        ) {
          cell.classList.add("today");
        }

        row.append(cell);
        date++;
      }
    }
    calendarBody.append(row);
  }

  addEvents(cachedEvents);
}

function prev() {
  if (thisMonth === 3 && thisYear === 2026) return;

  thisMonth--;
  if (thisMonth < 0) {
    thisMonth = 11;
    thisYear--;
  }

  calendarBody.innerHTML = "";
  generateCalendar();
}

function next() {
  if (thisMonth === 2 && thisYear === 2027) return;

  thisMonth++;
  if (thisMonth > 11) {
    thisMonth = 0;
    thisYear++;
  }

  calendarBody.innerHTML = "";
  generateCalendar();
}

function addEvents(events) {
  eventList.innerHTML = "";

  for (let i = 0; i < events.length; i++) {
    const relevant = events[i];
    const d = new Date(relevant.start.getFullYear(), relevant.start.getMonth(), relevant.start.getDate());
    const evEnd = new Date(relevant.end.getFullYear(), relevant.end.getMonth(), relevant.end.getDate());

    while (d <= evEnd) {
      if (d.getMonth() === thisMonth && d.getFullYear() === thisYear) {
        const alter = document.getElementById(String(d.getDate()));
        if (alter) alter.classList.add(relevant.type);
      }
      d.setDate(d.getDate() + 1);
    }

    if (
      (relevant.start.getFullYear() === thisYear || relevant.end.getFullYear() === thisYear) &&
      (relevant.start.getMonth() === thisMonth || relevant.end.getMonth() === thisMonth)
    ) {
      const child = document.createElement("li");
      const eventStartString =
        relevant.start.getFullYear() + "年" + monthList[relevant.start.getMonth()] + relevant.start.getDate() + "日";
      const eventEndString =
        relevant.end.getFullYear() + "年" + monthList[relevant.end.getMonth()] + relevant.end.getDate() + "日";

      if (relevant.start.getTime() !== relevant.end.getTime()) {
        child.textContent = relevant.title + "：" + eventStartString + " ～ " + eventEndString;
      } else {
        child.textContent = relevant.title + "：" + eventStartString;
      }
      child.classList.add(relevant.type);
      eventList.append(child);
    }
  }
}

function isValidDate(dateString) {
  const regex = /^\d{4}-\d{2}-\d{2}$/;
  return regex.test(dateString);
}

async function newEvent(name, begin, over, category) {
  if (!isValidDate(begin) || !isValidDate(over)) {
    alert("日付に誤りがあります");
    return;
  }

  const payload = {
    name: name,
    begin: begin,
    over: over,
    category: category
  };

  try {
    const response = await fetch(API_EVENTS_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(payload)
    });

    const data = await response.json();

    if (!response.ok) {
      alert(data.message || "イベントの登録に失敗しました。");
      return;
    }

    await fetchBackendEvents();
    calendarBody.innerHTML = "";
    generateCalendar();
    alert("イベントを登録しました。");
  } catch (error) {
    console.error("Error creating event:", error);
    alert("サーバーとの通信に失敗しました。");
  }
}

async function initCalendar() {
  await fetchBackendEvents();
  generateCalendar();
}

// ===== Laptop loan screen =====

let cachedStudents = [];
let cachedActiveLoans = [];

function formatJapaneseDate(dateString) {
  if (!dateString) return "－";
  const [year, month, day] = dateString.substring(0, 10).split("-").map(Number);
  return year + "年" + month + "月" + day + "日";
}

function toIsoDate(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return year + "-" + month + "-" + day;
}

function toggleLoanSection() {
  const section = document.getElementById("loanSection");
  section.hidden = !section.hidden;
  if (!section.hidden) {
    setDefaultLoanDate();
    refreshLoanScreen();
  }
}

async function fetchStudents() {
  try {
    const response = await fetch(API_STUDENTS_URL);
    if (!response.ok) {
      throw new Error("Failed to fetch students");
    }
    cachedStudents = await response.json();
  } catch (error) {
    console.error("Error loading students:", error);
    cachedStudents = [];
  }
}

async function fetchActiveLoans() {
  try {
    const response = await fetch(API_LOANS_URL + "?status=active");
    if (!response.ok) {
      throw new Error("Failed to fetch loans");
    }
    cachedActiveLoans = await response.json();
  } catch (error) {
    console.error("Error loading loans:", error);
    cachedActiveLoans = [];
  }
}

function findStudentName(studentId) {
  const student = cachedStudents.find((s) => s.studentId === studentId);
  if (student) {
    return student.className + "組 " + student.attendanceNo + "番 " + student.name;
  }
  return "不明な生徒";
}

function renderLoanList() {
  const body = document.getElementById("loanListBody");
  body.innerHTML = "";

  if (cachedActiveLoans.length === 0) {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.colSpan = 5;
    cell.textContent = "貸出中のパソコンはありません。";
    row.append(cell);
    body.append(row);
    return;
  }

  cachedActiveLoans.forEach((loan) => {
    const row = document.createElement("tr");

    const nameCell = document.createElement("td");
    nameCell.textContent = findStudentName(loan.studentId);
    row.append(nameCell);

    const laptopCell = document.createElement("td");
    laptopCell.textContent = loan.laptopNo;
    row.append(laptopCell);

    const loanDateCell = document.createElement("td");
    loanDateCell.textContent = formatJapaneseDate(loan.loanDate);
    row.append(loanDateCell);

    const dueDateCell = document.createElement("td");
    dueDateCell.textContent = formatJapaneseDate(loan.dueDate);
    row.append(dueDateCell);

    const actionCell = document.createElement("td");
    const returnButton = document.createElement("button");
    returnButton.textContent = "返却する";
    returnButton.onclick = function () {
      returnLoan(loan.id);
    };
    actionCell.append(returnButton);
    row.append(actionCell);

    body.append(row);
  });
}

function parseIsoDate(dateString) {
  const [year, month, day] = dateString.split("-").map(Number);
  return new Date(year, month - 1, day);
}

function addMonthsClamped(date, months) {
  const target = new Date(date.getFullYear(), date.getMonth() + months, 1);
  const lastDay = new Date(target.getFullYear(), target.getMonth() + 1, 0).getDate();
  return new Date(target.getFullYear(), target.getMonth(), Math.min(date.getDate(), lastDay));
}

function setDefaultLoanDate() {
  const loanInput = document.getElementById("loanLoanDate");
  if (!loanInput.value) {
    loanInput.value = toIsoDate(new Date());
  }
}

function validateLoanDates() {
  const loanValue = document.getElementById("loanLoanDate").value;
  const returnValue = document.getElementById("loanReturnDate").value;

  if (!loanValue) {
    alert("貸出日を入力してください。");
    return false;
  }
  if (!returnValue) {
    alert("返却日を入力してください。");
    return false;
  }

  const loanDate = parseIsoDate(loanValue);
  const returnDate = parseIsoDate(returnValue);

  if (returnDate.getTime() <= loanDate.getTime()) {
    alert("返却日は貸出日より後の日付を指定してください。");
    return false;
  }

  const maxDate = addMonthsClamped(loanDate, 2);
  if (returnDate.getTime() > maxDate.getTime()) {
    alert("返却日は貸出日から2か月以内の日付を指定してください。");
    return false;
  }

  return true;
}

async function refreshLoanScreen() {
  await Promise.all([fetchStudents(), fetchActiveLoans()]);
  renderLoanList();
}

async function createLoan() {
  const className = document.getElementById("loanClassName").value.trim();
  const attendanceNoRaw = document.getElementById("loanAttendanceNo").value;
  const name = document.getElementById("loanName").value.trim();
  const laptopNo = document.getElementById("loanLaptopNo").value.trim();
  const loanDate = document.getElementById("loanLoanDate").value;
  const returnDate = document.getElementById("loanReturnDate").value;
  const reason = document.getElementById("loanReason").value.trim();

  if (!className) {
    alert("クラスを入力してください。");
    return;
  }
  if (!attendanceNoRaw || Number(attendanceNoRaw) < 1) {
    alert("出席番号を入力してください。");
    return;
  }
  if (!name) {
    alert("名前を入力してください。");
    return;
  }
  if (!laptopNo) {
    alert("パソコン番号を入力してください。");
    return;
  }
  if (!validateLoanDates()) {
    return;
  }

  const payload = {
    className: className,
    attendanceNo: Number(attendanceNoRaw),
    name: name,
    laptopNo: laptopNo,
    loanDate: loanDate,
    returnDate: returnDate,
    reason: reason
  };

  try {
    const response = await fetch(API_LOANS_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(payload)
    });

    const data = await response.json();

    if (!response.ok) {
      alert(data.message || "貸出の登録に失敗しました。");
      return;
    }

    document.getElementById("loanForm").reset();
    setDefaultLoanDate();
    alert("貸出を登録しました。\n返却期限：" + formatJapaneseDate(data.dueDate));
    await refreshLoanScreen();
  } catch (error) {
    console.error("Error creating loan:", error);
    alert("サーバーとの通信に失敗しました。");
  }
}

async function returnLoan(loanId) {
  if (!confirm("返却処理を行いますか？")) {
    return;
  }

  try {
    const response = await fetch(API_LOANS_URL + "/" + loanId + "/return", {
      method: "POST"
    });

    const data = await response.json();

    if (!response.ok) {
      alert(data.message || "返却処理に失敗しました。");
      return;
    }

    alert("返却を登録しました。");
    await refreshLoanScreen();
  } catch (error) {
    console.error("Error returning loan:", error);
    alert("サーバーとの通信に失敗しました。");
  }
}

async function initLoanScreen() {
  setDefaultLoanDate();
  await fetchStudents();
}

initCalendar();
initLoanScreen();