package starsoverme.domain.home.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import starsoverme.domain.astro.service.AstroEventService;

import java.time.LocalDate;
import java.time.ZoneId;

@Controller
@RequiredArgsConstructor
public class HomeViewController {

    private final AstroEventService astroEventService;

    @GetMapping("/")
    public String home(Model model) {
        // 이번 달 천문현상
        model.addAttribute("currentMonth", LocalDate.now(ZoneId.of("Asia/Seoul")).getMonthValue());
        astroEventService.findMonthlyEvent().ifPresent(event -> {
            model.addAttribute("monthlyEvent", event.getEventName());
            model.addAttribute("monthlyDescription", event.getDescription());
        });
        model.addAttribute("dailyEvent", astroEventService.findDailyEventText().orElse(null));
        return "index";
    }
}