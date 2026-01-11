package com.anilozgur.test_takip;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etMat, etEde, etTar, etCog, etFen;
    Button btnKaydet, btnSifirla;
    TextView tvGunluk, tvHaftalik;
    RadioGroup rgGunler;
    Veritabani vt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vt = new Veritabani(this);

        etMat = findViewById(R.id.etMat);
        etEde = findViewById(R.id.etEde);
        etTar = findViewById(R.id.etTar);
        etCog = findViewById(R.id.etCog);
        etFen = findViewById(R.id.etFen);
        btnKaydet = findViewById(R.id.btnKaydet);
        btnSifirla = findViewById(R.id.btnSifirla);
        tvGunluk = findViewById(R.id.tvGunlukToplam);
        tvHaftalik = findViewById(R.id.tvHaftalikToplam);
        rgGunler = findViewById(R.id.rgGunler);
        haftalikToplamiguncelle();

        rgGunler.setOnCheckedChangeListener((group, checkedId) -> {
            etMat.setText("");
            etEde.setText("");
            etTar.setText("");
            etCog.setText("");
            etFen.setText("");

            RadioButton rb = findViewById(checkedId);
            String secilenGun = rb.getText().toString();

            SQLiteDatabase db = vt.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT SUM(soru_sayisi) FROM sorular WHERE gun_adi = '" + secilenGun + "'", null);

            if (cursor.moveToFirst()) {
                int gunlukToplam = cursor.getInt(0);
                tvGunluk.setText(secilenGun + " Günü Toplamı: " + gunlukToplam);
            } else {
                tvGunluk.setText(secilenGun + " Günü Toplamı: 0");
            }
            cursor.close();
            db.close();
        });

        btnKaydet.setOnClickListener(v -> {
            int seciliId = rgGunler.getCheckedRadioButtonId();
            if (seciliId == -1) {
                Toast.makeText(this, "Lütfen bir gün seçin!", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton rb = findViewById(seciliId);
            String gunAdi = rb.getText().toString();

            int mat = Integer.parseInt(etMat.getText().toString().isEmpty() ? "0" : etMat.getText().toString());
            int ede = Integer.parseInt(etEde.getText().toString().isEmpty() ? "0" : etEde.getText().toString());
            int tar = Integer.parseInt(etTar.getText().toString().isEmpty() ? "0" : etTar.getText().toString());
            int cog = Integer.parseInt(etCog.getText().toString().isEmpty() ? "0" : etCog.getText().toString());
            int fen = Integer.parseInt(etFen.getText().toString().isEmpty() ? "0" : etFen.getText().toString());

            int gunlukToplam = mat + ede + tar + cog + fen;

            SQLiteDatabase db = vt.getWritableDatabase();
            db.execSQL("INSERT INTO sorular (gun_adi, soru_sayisi) VALUES ('" + gunAdi + "', " + gunlukToplam + ")");
            db.close();

            tvGunluk.setText(gunAdi + " Günü Toplamı: " + gunlukToplam);
            haftalikToplamiguncelle();

            etMat.setText("");
            etEde.setText("");
            etTar.setText("");
            etCog.setText("");
            etFen.setText("");

        });

        btnSifirla.setOnClickListener(v -> {
            SQLiteDatabase db = vt.getWritableDatabase();
            db.execSQL("DELETE FROM sorular");
            db.close();

            tvGunluk.setText("Günlük Toplam: 0");
            haftalikToplamiguncelle();
        });
    }

    void haftalikToplamiguncelle() {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(soru_sayisi) FROM sorular", null);

        if (cursor.moveToFirst()) {
            int toplam = cursor.getInt(0);
            tvHaftalik.setText("Haftalık Çözülen Soru: " + toplam);
        }

        cursor.close();
        db.close();
    }
}