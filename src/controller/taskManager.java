package controller;

import model.task;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class taskManager {
    private ArrayList<task> daftarTugas = new ArrayList<>();

    public void tambahTugas(String namaTugas, LocalDateTime deadline) {
        daftarTugas.add(new task(namaTugas, deadline));
    }

    public void hapusTugas(int indeks) {
        if (indeks >= 0 && indeks < daftarTugas.size()) {
            daftarTugas.remove(indeks);
        }
    }

    public void tandaiSelesai(int indeks) {
        if (indeks >= 0 && indeks < daftarTugas.size()) {
            daftarTugas.get(indeks).tandaiSelesai();
        }
    }

    public void setDaftarTugas(ArrayList<task> tasks) {
        this.daftarTugas = tasks;
    }

    public ArrayList<task> getSemuaTugas() {
        return daftarTugas;
    }
}
