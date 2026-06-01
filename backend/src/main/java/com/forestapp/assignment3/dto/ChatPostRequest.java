package com.forestapp.assignment3.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatPostRequest {

    @NotBlank
    @Size(max = 500)
    private String content;
}
