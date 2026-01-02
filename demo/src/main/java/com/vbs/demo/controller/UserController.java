package com.vbs.demo.controller;

import com.vbs.demo.dto.DashboardDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.Admin;
import com.vbs.demo.models.History;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.AdminRepo;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    UserRepo userRepo;

    @Autowired
    AdminRepo adminRepo;

    @Autowired
    HistoryRepo historyRepo;

    @PostMapping("/register")
    public String signUp(@RequestBody User user)
    {
        User em = userRepo.findByEmail(user.getEmail());
        User use = userRepo.findByUsername(user.getUsername());

        if(em != null || use != null)
        {
            return "user already exists";
        }

        Admin em1 = adminRepo.findByEmail(user.getEmail());
        Admin use1 = adminRepo.findByUsername(user.getUsername());

        if(em1 != null || use1 != null)
        {
            return "admin already exists";
        }

        if(user.getRole().equalsIgnoreCase("customer"))
        {
            userRepo.save(user);

            History h = new History();
            h.setUserId(user.getId());
            h.setDescription("Welcome "+user.getUsername()+" to VBS! Your account has been created successfully.");
            h.setRole("customer");
            historyRepo.save(h);
        }
        else{
            Admin admin = new Admin();
            admin.setName(user.getName());
            admin.setUsername(user.getUsername());
            admin.setEmail(user.getEmail());
            admin.setPassword(user.getPassword());
            admin.setRole("admin");
            adminRepo.save(admin);

            History h = new History();
            h.setUserId(admin.getId());
            h.setDescription("Your administrator account has been successfully registered with Virtual Banking System.");
            h.setRole("admin");
            historyRepo.save(h);


        }

        return "Signup Successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto loginDto)
    {
        if(loginDto.getRole().equalsIgnoreCase("customer"))
        {
            User user = userRepo.findByUsername(loginDto.getUsername());

            if(user == null) return "User not found";
            else if (!user.getPassword().equals(loginDto.getPassword())) return "Password Incorrect";
            else if (!user.getRole().equals(loginDto.getRole())) return "Role Incorrect";
            return String.valueOf(user.getId());
        }
        else{
            Admin admin = adminRepo.findByUsername(loginDto.getUsername());

            if(admin == null) return "User not found";
            else if (!admin.getPassword().equals(loginDto.getPassword())) return "Password Incorrect";
            else if (!admin.getRole().equals(loginDto.getRole())) return "Role Incorrect";

            return String.valueOf(admin.getId());
        }
    }

    @GetMapping("/get-details/{id}")
    public DashboardDto dashboard(@PathVariable int id)
    {
        User user = userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DashboardDto dashboardDto = new DashboardDto();

        dashboardDto.setUsername(user.getUsername());
        dashboardDto.setBalance(user.getBalance());

        return dashboardDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto updateDto)
    {
        User user = userRepo.findById(updateDto.getId()).orElseThrow(()-> new RuntimeException("User not found"));

        History h = new History();

        if(updateDto.getKey().equalsIgnoreCase("name"))
        {
            if(updateDto.getValue().equals(user.getName())) return "Cannot be same";
            user.setName(updateDto.getValue());

            h.setDescription("Your profile name has been updated successfully");

        } else if (updateDto.getKey().equalsIgnoreCase("password")) {
            if(updateDto.getValue().equals(user.getPassword())) return "Cannot be same";
            user.setPassword(updateDto.getValue());

            h.setDescription("Your account password was changed successfully. If this wasn’t you, please contact support immediately.");

        } else if(updateDto.getKey().equalsIgnoreCase("email")){
            if(updateDto.getValue().equals(user.getEmail())) return "Cannot be same";

            User u1 = userRepo.findByEmail(updateDto.getValue());
            if(u1 != null)
            {
                return "Email Already Exists";
            }
            user.setEmail(updateDto.getValue());

            h.setDescription("Your registered email address has been updated successfully.");
        }
        else{
            return "Invalid key";
        }

        h.setUserId(user.getId());
        h.setRole("customer");
        historyRepo.save(h);
        userRepo.save(user);
        return "Update successfully";
    }


}
