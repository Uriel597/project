package com.example.survey.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.survey.entity.LaptopLoan;
import com.example.survey.entity.Student;
import com.example.survey.form.LaptopLoanForm;
import com.example.survey.repository.LaptopLoanRepository;
import com.example.survey.repository.StudentRepository;

class LaptopLoanServiceTest {

    private StudentRepository studentRepository;
    private LaptopLoanRepository laptopLoanRepository;
    private LaptopLoanService laptopLoanService;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        laptopLoanRepository = mock(LaptopLoanRepository.class);
        laptopLoanService = new LaptopLoanService(studentRepository, laptopLoanRepository);

        Student student = new Student(2510001, "仮乃生徒", "1A", 1, "25AS001", false, false, 0, 0);
        when(studentRepository.findByClassNameAndAttendanceNoAndName("1A", 1, "仮乃生徒"))
                .thenReturn(List.of(student));
        when(laptopLoanRepository.findByStudentIdAndReturnedDateIsNull(anyInt())).thenReturn(List.of());
        when(laptopLoanRepository.findByLaptopNoAndReturnedDateIsNull(anyString())).thenReturn(List.of());
        when(laptopLoanRepository.save(any(LaptopLoan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private LaptopLoanForm validForm() {
        LaptopLoanForm form = new LaptopLoanForm();
        form.setClassName("1A");
        form.setAttendanceNo(1);
        form.setName("仮乃生徒");
        form.setLaptopNo("25AS001");
        form.setLoanDate(LocalDate.of(2026, 12, 7));
        form.setReturnDate(LocalDate.of(2026, 12, 21));
        form.setReason("持帰り用");
        return form;
    }

    @Test
    void createsLoanWithGivenDates() {
        LaptopLoan loan = laptopLoanService.createLoan(validForm());

        assertEquals(LocalDate.of(2026, 12, 7).atStartOfDay(), loan.getLoanDate());
        assertEquals(LocalDate.of(2026, 12, 21), loan.getDueDate());
        assertTrue(loan.isActive());
    }

    @Test
    void rejectsMissingLoanDate() {
        LaptopLoanForm form = validForm();
        form.setLoanDate(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("貸出日を入力してください。", ex.getMessage());
    }

    @Test
    void rejectsMissingReturnDate() {
        LaptopLoanForm form = validForm();
        form.setReturnDate(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("返却日を入力してください。", ex.getMessage());
    }

    @Test
    void rejectsReturnDateBeforeLoanDate() {
        LaptopLoanForm form = validForm();
        form.setReturnDate(LocalDate.of(2026, 12, 6));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("返却日は貸出日より後の日付を指定してください。", ex.getMessage());
    }

    @Test
    void rejectsReturnDateOnSameDayAsLoanDate() {
        LaptopLoanForm form = validForm();
        form.setReturnDate(form.getLoanDate());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("返却日は貸出日より後の日付を指定してください。", ex.getMessage());
    }

    @Test
    void rejectsReturnDateBeyondTwoMonths() {
        LaptopLoanForm form = validForm();
        form.setLoanDate(LocalDate.of(2026, 1, 15));
        form.setReturnDate(LocalDate.of(2026, 3, 16));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("返却日は貸出日から2か月以内の日付を指定してください。", ex.getMessage());
    }

    @Test
    void acceptsReturnDateExactlyTwoMonthsLater() {
        LaptopLoanForm form = validForm();
        form.setLoanDate(LocalDate.of(2026, 1, 15));
        form.setReturnDate(LocalDate.of(2026, 3, 15));

        LaptopLoan loan = laptopLoanService.createLoan(form);

        assertEquals(LocalDate.of(2026, 3, 15), loan.getDueDate());
    }

    @Test
    void acceptsMonthEndDateClampedToShorterMonth() {
        LaptopLoanForm form = validForm();
        form.setLoanDate(LocalDate.of(2026, 1, 31));
        form.setReturnDate(LocalDate.of(2026, 3, 31));

        LaptopLoan loan = laptopLoanService.createLoan(form);

        assertEquals(LocalDate.of(2026, 3, 31), loan.getDueDate());
    }

    @Test
    void rejectsUnknownStudent() {
        LaptopLoanForm form = validForm();
        form.setName("存在しない生徒");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("該当する生徒が見つかりません。クラス・出席番号・名前を確認してください。", ex.getMessage());
    }

    @Test
    void rejectsStudentWithActiveLoan() {
        LaptopLoanForm form = validForm();
        when(laptopLoanRepository.findByStudentIdAndReturnedDateIsNull(anyInt()))
                .thenReturn(List.of(new LaptopLoan()));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("この生徒は既にパソコンを借りています。先に返却してください。", ex.getMessage());
    }

    @Test
    void rejectsLaptopAlreadyOnLoan() {
        LaptopLoanForm form = validForm();
        when(laptopLoanRepository.findByLaptopNoAndReturnedDateIsNull("25AS001"))
                .thenReturn(List.of(new LaptopLoan()));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> laptopLoanService.createLoan(form));

        assertEquals("このパソコンは現在貸出中です。", ex.getMessage());
    }

    @Test
    void findActiveLoansOnlyForGivenClass() {
        LaptopLoan loan = new LaptopLoan();
        when(laptopLoanRepository.findActiveByStudentClassName("1A")).thenReturn(List.of(loan));

        List<LaptopLoan> loans = laptopLoanService.findLoans("active", "1A");

        assertEquals(1, loans.size());
        assertEquals(loan, loans.get(0));
    }

    @Test
    void findLoansWithoutStatusReturnsAllLoansOfClass() {
        when(laptopLoanRepository.findByStudentClassName("2A")).thenReturn(List.of(new LaptopLoan()));

        assertEquals(1, laptopLoanService.findLoans(null, "2A").size());
    }

    @Test
    void findLoansWithoutClassReturnsEmpty() {
        assertTrue(laptopLoanService.findLoans("active", null).isEmpty());
        assertTrue(laptopLoanService.findLoans("active", "  ").isEmpty());
    }
}
