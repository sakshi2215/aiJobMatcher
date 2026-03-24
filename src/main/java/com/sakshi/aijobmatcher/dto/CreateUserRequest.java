package com.sakshi.aijobmatcher.dto;



import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String location;
    private int experience;

}