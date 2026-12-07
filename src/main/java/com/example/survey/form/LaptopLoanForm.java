package com.example.survey.form;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LaptopLoanForm {

    @NotBlank(message = "クラスを入力してください。")
    @Size(max = 2, message = "クラスは2文字以内で入力してください。")
    private String className;

    @NotNull(message = "出席番号を入力してください。")
    private Integer attendanceNo;

    @NotBlank(message = "名前を入力してください。")
    @Size(max = 50, message = "名前は50文字以内で入力してください。")
    private String name;

    @NotBlank(message = "パソコン番号を入力してください。")
    @Size(max = 20, message = "パソコン番号は20文字以内で入力してください。")
    private String laptopNo;

    @NotNull(message = "貸出日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate loanDate;

    @NotNull(message = "返却日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate returnDate;

    @Size(max = 200, message = "理由は200文字以内で入力してください。")
    private String reason;
}
