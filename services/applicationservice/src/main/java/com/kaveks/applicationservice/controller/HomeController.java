package com.kaveks.applicationservice.controller;

import com.kaveks.commonlib.domain.user.UserRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/applications")
    public String home(){
        return "Service for managing job applications " + UserRole.ROLE_JOB_SEEKER;
    }
}
