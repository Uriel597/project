const classSelect = document.getElementById("loginClassName");
const studentSelect = document.getElementById("loginStudentName");
const loginForm = document.getElementById("loginForm");

const LOGIN_STUDENTS_URL = "/login/students";

const PLACEHOLDER_OPTION_HTML =
  '<option value="" disabled selected>選択してください</option>';

async function loadStudentNames() {
  const className = classSelect.value;

  studentSelect.innerHTML = PLACEHOLDER_OPTION_HTML;
  studentSelect.disabled = true;

  if (!className) {
    return;
  }

  try {
    const response = await fetch(
      LOGIN_STUDENTS_URL + "?className=" + encodeURIComponent(className)
    );
    if (!response.ok) {
      throw new Error("Failed to fetch students");
    }

    const students = await response.json();
    if (!Array.isArray(students)) {
      throw new Error("Unexpected response");
    }

    students.forEach((student) => {
      const option = document.createElement("option");
      option.value = student.name;
      option.textContent = student.attendanceNo + "番 " + student.name;
      studentSelect.append(option);
    });

    if (students.length > 0) {
      studentSelect.disabled = false;
      studentSelect.selectedIndex = 0;
    }
  } catch (error) {
    console.error("Error loading students:", error);
    alert("生徒の取得に失敗しました。");
  }
}

classSelect.addEventListener("change", loadStudentNames);

if (classSelect.value) {
  loadStudentNames();
}

loginForm.addEventListener("submit", (event) => {
  if (!classSelect.value) {
    alert("クラスを選択してください。");
    event.preventDefault();
    return;
  }
  if (!studentSelect.value) {
    alert("名前を選択してください。");
    event.preventDefault();
  }
});
