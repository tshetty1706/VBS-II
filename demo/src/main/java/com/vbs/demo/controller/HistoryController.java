package com.vbs.demo.controller;

import com.vbs.demo.models.History;
import com.vbs.demo.repositories.HistoryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class HistoryController {

    @Autowired
    HistoryRepo historyRepo;

    @GetMapping("/notification/{id}")
    public List<History> notification(@PathVariable int id)
    {
        return historyRepo.findAllByUserIdAndRole(id,"customer");
    }

    @GetMapping("/histories/{id}")
    public List<History> history(@PathVariable int id)
    {
        return historyRepo.findAllByUserIdAndRole(id,"admin");
    }
}
