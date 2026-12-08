package com.example.survey.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginForm {

    @NotBlank(message = "クラスを選択してください。")
    @Size(max = 2, message = "クラスは2文字以内で入力してください。")
    private String className;

    @NotBlank(message = "名前を選択してください。")
    @Size(max = 50, message = "名前は50文字以内で入力してください。")
    private String name;
}
