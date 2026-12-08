package com.example.survey.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.survey.entity.Student;
import com.example.survey.form.LoginForm;
import com.example.survey.service.LoginService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class LoginController {

    public static final String SESSION_LOGIN_STUDENT = "loginStudent";

    private final LoginService loginService;

    @GetMapping("/")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(SESSION_LOGIN_STUDENT) != null) {
            return "redirect:/index";
        }
        prepareLoginModel(model, null);
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute LoginForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();
            prepareLoginModel(model, null);
            model.addAttribute("errorMessage", message);
            return "login";
        }

        try {
            Student student = loginService.login(form);
            session.setAttribute(SESSION_LOGIN_STUDENT, student);
            return "redirect:/index";
        } catch (IllegalArgumentException ex) {
            prepareLoginModel(model, form.getClassName());
            model.addAttribute("errorMessage", ex.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/login/students")
    @ResponseBody
    public List<Student> getStudentsForLogin(@RequestParam String className) {
        return loginService.findStudentsByClassName(className);
    }

    private void prepareLoginModel(Model model, String selectedClassName) {
        model.addAttribute("classNames", loginService.findClassNames());
        model.addAttribute("selectedClassName", selectedClassName);
    }
}
