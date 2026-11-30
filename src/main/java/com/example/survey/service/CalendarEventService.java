package com.example.survey.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.survey.entity.CalendarEvent;
import com.example.survey.form.CalendarEventForm;
import com.example.survey.repository.CalendarEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarEventService {

    private final CalendarEventRepository calendarEventRepository;

    public List<CalendarEvent> findByYearMonth(int year, int month) {
        YearMonth targetMonth = YearMonth.of(year, month);
        LocalDate monthStart = targetMonth.atDay(1);
        LocalDate monthEnd = targetMonth.atEndOfMonth();

        return calendarEventRepository
                .findByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateAsc(
                        monthEnd,
                        monthStart
                );
    }

    public List<CalendarEvent> findAll() {
        return calendarEventRepository.findAll();
    }

    @Transactional
    public CalendarEvent createEvent(CalendarEventForm form) {
        if (form.getOver().isBefore(form.getBegin())) {
            throw new IllegalArgumentException("終了日は開始日以降の日付を指定してください。");
        }

        CalendarEvent event = new CalendarEvent();
        event.setTitle(form.getName().trim());
        event.setStartDate(form.getBegin());
        event.setEndDate(form.getOver());
        event.setCategory(form.getCategory());

        return calendarEventRepository.save(event);
    }
}