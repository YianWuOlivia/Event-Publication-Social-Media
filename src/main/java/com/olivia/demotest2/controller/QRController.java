package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.QRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/qrcode")
public class QRController {

    @Autowired
    private QRService qrCodeService;  // Autowiring QRCodeService

    // Endpoint to generate QR code and upload to Aliyun OSS

    /**
     * 生成QR码
     * @param object
     * @return
     */
    @PostMapping("/generate")
    public ResponseEntity<String> generateQRCode(@RequestBody Object object) {
        try {
            // Generate QR code and upload it to Aliyun OSS
            String qrCodeUrl = qrCodeService.generateQRCode(object);
            return ResponseEntity.ok(qrCodeUrl); // Return the URL of the uploaded QR code
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error generating or uploading QR code.");
        }
    }

    // Endpoint to scan a QR code (remains the same)

    /**
     * 扫描QR码
     * @param file
     * @return
     */
    @PostMapping("/scan")
    public ResponseEntity<String> scanQRCode(@RequestParam("file") MultipartFile file) {
        try {
            // Decode the QR code
            String decodedText = qrCodeService.scanQRCode(file);
            return ResponseEntity.ok(decodedText); // Return the decoded string from the QR code
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error decoding QR code.");
        }
    }
}
