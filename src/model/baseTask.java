package model;

import java.time.LocalDateTime;

public class baseTask {
    protected String namaTugas;
    protected LocalDateTime deadline;

    public baseTask(String namaTugas, LocalDateTime deadline) {
        this.namaTugas = namaTugas;
        this.deadline = deadline;
    }

    public String getNamaTugas() {
        return namaTugas;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }
}
