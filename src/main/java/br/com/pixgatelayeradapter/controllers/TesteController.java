package br.com.pixgatelayeradapter.controllers;

import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/outbox")
public class TesteController {

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @GetMapping
    public List<OutboxEvent> get() {
        return outboxEventRepository.findTop100PublishedFalse();
    }
}
