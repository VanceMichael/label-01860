package com.mcserver.controller;

import com.mcserver.dto.R;
import com.mcserver.service.PlayerStatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerStatController {

    private final PlayerStatService playerStatService;

    @GetMapping("/ranking")
    public R<?> ranking(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(defaultValue = "playTime") String sortBy) {
        return R.ok(playerStatService.ranking(page, size, sortBy));
    }

    @GetMapping("/stats")
    public R<?> stats() {
        return R.ok(playerStatService.stats());
    }
}
