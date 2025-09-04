package com.timer;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Controller
public class CountdownController {
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("targetDate", "");
        model.addAttribute("timeRemaining", "");
        model.addAttribute("isRunning", false);
        return "index";
    }

    @PostMapping("/start")
    public String startCountdown(@RequestParam("targetDate") String targetDateStr,
                                 Model model) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime targetDate = LocalDateTime.parse(targetDateStr, formatter);
            LocalDateTime now = LocalDateTime.now();

            if (targetDate.isBefore(now)) {
                model.addAttribute("error", "Target date must be in the future");
                model.addAttribute("targetDate", targetDateStr);
                return "index";
            }

            long secondsRemaining = ChronoUnit.SECONDS.between(now, targetDate);
            String timeRemaining = formatTime(secondsRemaining);

            model.addAttribute("targetDate", targetDateStr);
            model.addAttribute("timeRemaining", timeRemaining);
            model.addAttribute("isRunning", true);

        } catch (Exception e) {
            model.addAttribute("error", "Invalid date format");
            model.addAttribute("targetDate", targetDateStr);
        }

        return "index";
    }

    private String formatTime(long totalSeconds) {
        long days = totalSeconds / (24 * 3600);
        long hours = (totalSeconds % (24 * 3600)) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return String.format("%d days, %02d:%02d:%02d", days, hours, minutes, seconds);
    }
}
