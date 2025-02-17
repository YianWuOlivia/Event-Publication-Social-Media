package com.olivia.demotest2.Service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.olivia.demotest2.entity.InMemoryMultipartFile;
import com.olivia.demotest2.utils.AliOSSUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service // Mark this as a Spring service to be managed by Spring
public class QRService {

    @Autowired // Autowire the AliyunOSSUtils bean
    private AliOSSUtils aliyunOSSUtils;

    // Method to generate QR code, save it to Aliyun OSS and return the URL
    public String generateQRCode(Object object) throws Exception {
        // Serialize the object to a string (e.g., JSON format or simple string representation)
        String data = serializeObjectToString(object);

        // Set QR code encoding parameters
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1); // Margin size

        // Generate QR code as a BitMatrix
        MultiFormatWriter writer = new MultiFormatWriter();
        BitMatrix bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 200, 200, hints);

        // Convert the BitMatrix to an image
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        // Convert the BufferedImage to MultipartFile for upload
        MultipartFile qrCodeFile = convertImageToMultipartFile(image);

        // Upload the file to Aliyun OSS and return the URL
        return aliyunOSSUtils.upload(qrCodeFile);
    }

    // Helper method to serialize an object into a string
    private String serializeObjectToString(Object object) throws Exception {
        // Convert the object into a simple string format
        // (You can use JSON libraries like Jackson or Gson for complex objects)
        return object.toString(); // Simple toString() for this example
    }

    // Helper method to convert BufferedImage to MultipartFile
    private MultipartFile convertImageToMultipartFile(BufferedImage image) throws IOException {
        // Convert BufferedImage to byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();

        // Return as MultipartFile
        return new InMemoryMultipartFile("qrcode.png", "image/png", imageBytes);
    }

    public String scanQRCode(MultipartFile file) throws Exception {
        BufferedImage bufferedImage = ImageIO.read(file.getInputStream());

        // Convert BufferedImage to pixel data (integer array)
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();
        int[] pixels = new int[width * height];
        bufferedImage.getRGB(0, 0, width, height, pixels, 0, width);

        // Create LuminanceSource from the pixel data
        LuminanceSource source = new RGBLuminanceSource(width, height, pixels);

        // Convert LuminanceSource to BinaryBitmap
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        // Use ZXing's MultiFormatReader to decode the QR code
        MultiFormatReader reader = new MultiFormatReader();
        try {
            com.google.zxing.Result result = reader.decode(bitmap);  // Pass BinaryBitmap instead of LuminanceSource
            return result.getText(); // Return the decoded text from the QR code
        } catch (NotFoundException e) {
            throw new Exception("QR Code not found in the image", e);
        }
    }

}
