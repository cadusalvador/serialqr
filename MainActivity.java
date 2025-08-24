package com.example.serialqrcodeapp;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class MainActivity extends AppCompatActivity {

    private ImageView qrCodeImageView;
    private TextView serialNumberTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        qrCodeImageView = findViewById(R.id.qrCodeImageView);
        serialNumberTextView = findViewById(R.id.serialNumberTextView);

        String serialNumber = "";

        // Lógica condicional para tratar Build.getSerial() a partir do Android 10 (API 29)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10 (API 29) ou superior
            try {
                // Tenta obter o número de série (irá lançar SecurityException)
                serialNumber = Build.getSerial();
                // Se chegar aqui, significa que de alguma forma o acesso foi permitido (improvável para apps normais)
                // ou estamos em um ambiente de teste com permissões especiais.
                // Para o propósito deste exercício, vamos assumir que sempre falhará aqui.
                displayErrorMessage();
            } catch (SecurityException e) {
                // Captura a SecurityException esperada
                displayErrorMessage();
            }
        } else {
            // Android 9 (API 28) ou anterior
            try {
                serialNumber = Build.getSerial();
                if (serialNumber != null && !serialNumber.isEmpty() && !serialNumber.equalsIgnoreCase(Build.UNKNOWN)) {
                    serialNumberTextView.setText("Número de Série: " + serialNumber);
                    generateQRCode(serialNumber);
                } else {
                    serialNumberTextView.setText("Número de Série não disponível.");
                }
            } catch (SecurityException e) {
                // Embora menos comum em versões antigas, ainda é bom tratar
                serialNumberTextView.setText("Erro de permissão ao acessar o número de série.");
            }
        }
    }

    private void displayErrorMessage() {
        String errorMessage = "ACESSO NEGADO PELO ANDROID. Devido a restrições de segurança do Android 10+, este app não pode ler o número de série automaticamente. Por favor, use o método manual: disque *#06# para visualizá-lo.";
        serialNumberTextView.setText(errorMessage);
        qrCodeImageView.setImageDrawable(null); // Limpa qualquer QR Code existente
    }

    private void generateQRCode(String text) {
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(text, BarcodeFormat.QR_CODE, 500, 500);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            qrCodeImageView.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
            serialNumberTextView.setText("Erro ao gerar QR Code.");
        }
    }
}
