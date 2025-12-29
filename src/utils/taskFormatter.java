package utils;

import model.task;

import  java.time.format.DateTimeFormatter;

public class taskFormatter {
    private static final DateTimeFormatter formatter = DateTimeFormatter .ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static String format(task t) {
        String deadlineText;

        if(t.getDeadline() == null) {
            deadlineText = "tidak ditentukan";
        } else {
            deadlineText = t.getDeadline().format(formatter);
        }

        return (t.isSelesai() ? "[✓] " : "[ ] ") 
               + t.getNamaTugas() 
               + " - " 
               + deadlineText;
    }
}
