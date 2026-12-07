package com.example.survey.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

//@Slf4j
@Controller // 窓口クラスとして登録
@RequiredArgsConstructor

public class CalendarController {
	//private final CalendarService calendarService;
	
	@GetMapping("/index")
    public String index() {
        System.out.print("text");
		return "index";
    }
	
	
}
