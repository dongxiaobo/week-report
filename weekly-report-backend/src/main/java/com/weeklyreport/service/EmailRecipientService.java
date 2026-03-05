package com.weeklyreport.service;

import com.weeklyreport.entity.EmailRecipient;
import com.weeklyreport.mapper.EmailRecipientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmailRecipientService {

    private final EmailRecipientMapper emailRecipientMapper;

    public List<EmailRecipient> listAll() {
        return emailRecipientMapper.selectAll();
    }

    public EmailRecipient getById(Long id) {
        return emailRecipientMapper.selectById(id);
    }

    public EmailRecipient save(EmailRecipient recipient) {
        if (recipient.getIsDefault() == null) recipient.setIsDefault(0);
        if (recipient.getId() == null) {
            emailRecipientMapper.insert(recipient);
        } else {
            emailRecipientMapper.updateById(recipient);
        }
        return recipient;
    }

    public void delete(Long id) {
        emailRecipientMapper.deleteById(id);
    }

    public List<String> listGroups() {
        return emailRecipientMapper.selectAll().stream()
                .map(EmailRecipient::getGroupName)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
