package com.vbs.demo.controller;


import com.vbs.demo.dto.AdminDto;
import com.vbs.demo.models.Admin;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.AdminRepo;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class AdminController {
    @Autowired
    AdminRepo adminRepo;

    @Autowired
    UserRepo userRepo;

    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionRepo transactionRepo;

    @GetMapping("admin/{id}")
    public AdminDto info(@PathVariable int id)
    {
        Admin admin = adminRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
        AdminDto adminDto = new AdminDto();

        adminDto.setName(admin.getName());
        adminDto.setUsername(admin.getUsername());

        return adminDto;
    }

    @GetMapping("/users")
    public List<User> userList(@RequestParam String sortBy,@RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort = Sort.by(sortBy).descending();  //Sort.by() is a function in which we pass, condition(id,name,userName,etc) based on which we have to sort
        }
        else{
            sort = Sort.by(sortBy).ascending();
        }

        return userRepo.findAllByRole("customer",sort);
    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user,@PathVariable int adminId)
    {
        if (userRepo.existsByUsername(user.getUsername()) || userRepo.existsByEmail(user.getEmail())) {
            return "User already exists";
        }

        Admin admin = adminRepo.findById(adminId).orElseThrow(()->new RuntimeException("User not found"));
        user.setRole("customer");
        userRepo.save(user);

        History h1 = new History();
        h1.setDescription("Admin "+admin.getUsername()+" Created User "+user.getUsername());
        h1.setUserId(adminId);
        h1.setRole("admin");
        historyRepo.save(h1);

        History h2 = new History();
        h2.setDescription("👤 Your account has been successfully created by an administrator. "+admin.getUsername()+"You can now log in and start using Virtual Banking System services ");
        h2.setUserId(user.getId());
        h2.setRole("customer");
        historyRepo.save(h2);

        if(user.getBalance()>0)
        {
            Transaction t = new Transaction();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Rs. "+user.getBalance()+" Deposit Successful");
            t.setUserId(user.getId());
            transactionRepo.save(t);
        }
        return "Added Successfully";
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword)
    {
        return userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String delete(@PathVariable int userId,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId).orElseThrow(()-> new RuntimeException("User not found"));

        if(user.getBalance()>0)
        {
            return "Balance Should be zero";
        }

        userRepo.delete(user);
        History h1 = new History();
        Admin admin = adminRepo.findById(adminId).orElseThrow(()->new RuntimeException("User not found"));
        h1.setDescription("Admin "+admin.getUsername()+" Deleted User "+user.getUsername());
        h1.setUserId(adminId);
        h1.setRole("admin");
        historyRepo.save(h1);

        return "Deleted successfully";
    }

}
