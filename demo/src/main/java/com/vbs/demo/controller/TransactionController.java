package com.vbs.demo.controller;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")

public class TransactionController {

    @Autowired
    TransactionRepo transactionRepo;

    @Autowired
    UserRepo userRepo;

    @Autowired
    HistoryRepo historyRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj)
    {
        if(obj.getAmount()<1)
        {
            return "Deposit amount must be greater than zero";
        }
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double nBalance = user.getBalance() + obj.getAmount();

        Transaction t = new Transaction();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(nBalance);
        t.setDescription("Rs. "+obj.getAmount()+" Deposit Successful");
        t.setUserId(obj.getId());
        user.setBalance(nBalance);
        userRepo.save(user);
        transactionRepo.save(t);

        if(user.getBalance()<1000)
        {
            History h = new History();
            h.setUserId(user.getId());
            h.setDescription("Alert: Available balance is below the required threshold");
            h.setRole("customer");
            historyRepo.save(h);
        }
        return "Deposit successful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj)
    {
        if(obj.getAmount()<1)
        {
            return "Amount withdrawing should be greater than 0";
        }

        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double nBalance = user.getBalance() - obj.getAmount();

        if(nBalance<0)
        {
            return "Balance insufficient";
        }

        Transaction t = new Transaction();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(nBalance);
        t.setDescription("Rs. "+obj.getAmount()+" Withdraw Successful");
        t.setUserId(obj.getId());
        user.setBalance(nBalance);
        userRepo.save(user);
        transactionRepo.save(t);

        if(user.getBalance()<1000)
        {
            History h = new History();
            h.setUserId(user.getId());
            h.setDescription("Alert: Available balance is below the required threshold");
            h.setRole("customer");
            historyRepo.save(h);
        }

        return "Withdrawal successful";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("Not Found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if (rec == null) {
            return "Receiver Not Found";
        }
        if (sender.getId() == rec.getId()) {
            return "Self transaction not allowed";
        }
        if (obj.getAmount() < 1) {
            return "Invalid Amount";
        }

        double sbalance = sender.getBalance() - obj.getAmount();
        if (sbalance < 0) {
            return "Insufficient Balance";
        }
        double rbalance = rec.getBalance() + obj.getAmount();

        sender.setBalance(sbalance);
        rec.setBalance(rbalance);
        userRepo.save(sender);
        userRepo.save(rec);

        Transaction t1 = new Transaction();
        Transaction t2 = new Transaction();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs " + obj.getAmount() + " Sent to user " + obj.getUsername());
        t1.setUserId(sender.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rbalance);
        t2.setDescription("Rs " + obj.getAmount() + " Received from user " + sender.getUsername());
        t2.setUserId(rec.getId());

        transactionRepo.save(t1);
        transactionRepo.save(t2);

        if(sender.getBalance()<1000)
        {
            History h = new History();
            h.setUserId(sender.getId());
            h.setDescription("Alert: Available balance is below the required threshold");
            h.setRole("customer");
            historyRepo.save(h);
        }

        if(rec.getBalance()<1000)
        {
            History h = new History();
            h.setUserId(rec.getId());
            h.setDescription("Alert: Available balance is below the required threshold");
            historyRepo.save(h);
        }

        return "Transfer Done successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transaction> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }


}
