package com.eventease.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.eventease.dto.QRCodeRequestDto;
import com.eventease.serviceImpl.QrCodeServiceImpl;
import com.eventease.serviceImpl.TicketServiceImpl;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final QrCodeServiceImpl qrCodeService;
    private final TicketServiceImpl ticketService;

    public TicketController(
            QrCodeServiceImpl qrCodeService,
            TicketServiceImpl ticketService) {
        this.qrCodeService = qrCodeService;
        this.ticketService = ticketService;
    }

    @PostMapping(
            value = "/qr",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> generateQrCode(
            @RequestBody QRCodeRequestDto request) {

        if (request == null || request.getQrToken() == null
                || request.getQrToken().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        boolean validToken =
                ticketService.isValidQrToken(request.getQrToken());

        if (!validToken) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        byte[] qrImage =
                qrCodeService.generateQrCode(request.getQrToken());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setCacheControl("no-store");

        return new ResponseEntity<>(
                qrImage, headers, HttpStatus.OK);
    }
}

