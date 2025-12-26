package ru.bsuedu.lab.lab1;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedList;
import java.util.List;

@RestController
public class MessageController {
    private List<UserMessage> userMessages = new LinkedList<>();
    private int limitMessages = 0;
    private LocalDateTime date;
    
    @GetMapping("/")
    public String helloWorld() {
        return "Hello, World!";
    }

    @GetMapping("/messages")
    public List<String> getAllMessages() {
        List<String> list = new LinkedList<>();
        for (UserMessage userMessage: userMessages) {
            list.add(userMessage.getMessage());
        }
        return list;
    }

    @PostMapping("/messages")
    public String publishMessage(@RequestBody String message) {
        if (message.isEmpty()) {
            return "An empty message cannot be published!";
        }
        userMessages.add(new UserMessage(message));
        if (limitMessages != 0) {
            while (userMessages.size() > limitMessages) {
                ((LinkedList<UserMessage>) userMessages).remove();
            }
        }
        return "Message published successfully!";
    }

    @PutMapping("/messages/{index}")
    public String updateMessage(@PathVariable int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.set(index, new UserMessage(message));
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages/{index}")
    public String deleteMessage(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages")
    public String clearAllMessages() {
        userMessages.clear();
        return "All messages clear";
    }

    @GetMapping("/messages/{index}")
    public String getMessageByIndex(@PathVariable int index) {
        if (index < 0 || index >= userMessages.size()) {
            return "Message not found at index " + index;
        }
        return userMessages.get(index).getMessage();
    }

    @GetMapping("/messages/count")
    public String countMessages() {
        return Integer.toString(userMessages.size());
    }

    @GetMapping("/messages/limit")
    public String getLimitMessages() {
        return Integer.toString(limitMessages);
    }

    @PutMapping("/messages/limit")
    public String setLimitMessages(@RequestBody String limit) {
        if (!limit.matches("\\d+")) {
            return "Wrong number";
        }
        limitMessages = Integer.parseInt(limit);
        return "Success";
    }

    @GetMapping("messages/afterDate")
    public List<String> getMessageAfterDate() {
        List<String> list = new LinkedList<>();
        for (UserMessage userMessage: userMessages) {
            if (date.isBefore(userMessage.getCreationDate())) {
                list.add(userMessage.getMessage());
            }
        }
        return list;
    }

    @GetMapping("messages/afterDate/date")
    public String getDate() {
        return date.toString();
    }

    @PutMapping("messages/afterDate/date")
    public String setDate(@RequestBody String date) {
        try {
            this.date = LocalDateTime.parse(date, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
        }
        catch (DateTimeParseException e) {
            System.err.println(e);
            return "Wrong date format";
        }
        return "Success";
    }
}