package model;

import java.time.LocalDateTime;

public class task extends baseTask {
    private boolean selesai;

    public static final String DEFAULT_DEADLINE = "Tidak ditentukan";

    public task(String namaTugas, LocalDateTime deadline) {
        super(namaTugas, deadline);
        this.selesai = false;
    }

    public void tandaiSelesai() {
        this.selesai = true;
    }

    public boolean isSelesai() {
        return selesai;
    }
}
