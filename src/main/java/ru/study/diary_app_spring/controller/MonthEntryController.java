package ru.study.diary_app_spring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.study.diary_app_spring.customHandlers.ApiResponse;
import ru.study.diary_app_spring.dto.LightMonthEntryDTO;
import ru.study.diary_app_spring.dto.MonthEntryDTO;
import ru.study.diary_app_spring.service.MonthEntryService;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("month-entry")
@RequiredArgsConstructor
public class MonthEntryController {
    private final MonthEntryService monthEntryService;

    @PostMapping(value = "create-update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> createUpdateEntry(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestPart("entry")
            MonthEntryDTO monthEntryDTO,
            @RequestPart(value = "photos", required = false)
            List<MultipartFile> photos){
        String login = userDetails.getUsername();
        monthEntryService.createOrUpdateMonth(login, monthEntryDTO, photos);
        ApiResponse response = new ApiResponse(
                "Month entry successfully created/updated",
                HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("get-all")
    public ResponseEntity<List<LightMonthEntryDTO>> getAllMonthEntries(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(monthEntryService.getAllMonths(userDetails.getUsername()));
    }

    @GetMapping("get")
    public ResponseEntity<MonthEntryDTO> getMonthEntry(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam YearMonth month) {
        return ResponseEntity.ok(monthEntryService.getMonth(userDetails.getUsername(), month));
    }

    @DeleteMapping("delete")
    public ResponseEntity<ApiResponse> deleteMonthEntry(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam YearMonth month) {
        monthEntryService.deleteMonth(userDetails.getUsername(), month);
        ApiResponse response = new ApiResponse(
                "Month entry successfully deleted",
                HttpStatus.OK.value());
        return ResponseEntity.ok(response);
    }

}
