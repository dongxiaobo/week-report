package com.weeklyreport.controller;

import com.weeklyreport.controller.vo.Result;
import com.weeklyreport.entity.EmailGroup;
import com.weeklyreport.entity.EmailRecipient;
import com.weeklyreport.service.EmailGroupService;
import com.weeklyreport.service.EmailRecipientService;
import lombok.RequiredArgsConstructor; 
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/email-recipient")
@RequiredArgsConstructor
public class EmailRecipientController {

    private final EmailRecipientService emailRecipientService;
    private final EmailGroupService emailGroupService;

    @GetMapping("/list")
    public Result<List<EmailRecipient>> list() {
        return Result.ok(emailRecipientService.listAll());
    }

    @GetMapping("/{id}")
    public Result<EmailRecipient> get(@PathVariable Long id) {
        return Result.ok(emailRecipientService.getById(id));
    }

    @PostMapping("/save")
    public Result<EmailRecipient> save(@RequestBody EmailRecipient recipient) {
        return Result.ok(emailRecipientService.save(recipient));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        emailRecipientService.delete(id);
        return Result.ok(null);
    }

    @GetMapping("/groups")
    public Result<List<String>> groups() {
        List<String> names = emailGroupService.listAll().stream()
                .map(EmailGroup::getName)
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
        return Result.ok(names);
    }
}
