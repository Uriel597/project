package com.example.survey.form;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.survey.entity.EventCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CalendarEventForm {

    @NotBlank(message = "タイトルを入力してください。")
    @Size(max = 100, message = "タイトルは100文字以内で入力してください。")
    private String name;

    @NotNull(message = "開始日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate begin;

    @NotNull(message = "終了日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate over;

    @NotNull(message = "カテゴリーを選択してください。")
    private EventCategory category;
}