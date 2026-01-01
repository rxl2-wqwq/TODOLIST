package storage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import model.task;

import java.time.LocalDateTime;

public class taskStorage {
    public static final String SEPARATOR = "|";

    public static void save(List<task> tasks, String filename) {
        try(BufferedWriter writer = new BufferedWriter (new FileWriter(filename))) {
            for(task t : tasks) {
                String nama = t.getNamaTugas();
                String deadline = (t.getDeadline() == null) ? "null" : t.getDeadline().toString();
                Boolean selesai = t.isSelesai();

                writer.write(nama + SEPARATOR + deadline + SEPARATOR + selesai);
                writer.newLine();
            }
        } catch(IOException e) {
            System.out.println("gagal nyinpan file" + e.getMessage());
        }
    }

    public static List<task> load(String filename) {
        List<task> tasks = new ArrayList<>();

        File file = new File (filename);
        if(!file.exists()) {
           return tasks; 
        }

        try(BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;

            while((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");

                String nama = data[0];
                LocalDateTime deadline = data[1].equals("null") ? null : LocalDateTime.parse(data[1]);
                Boolean selesai = Boolean.parseBoolean(data[2]);

                task t = new task(nama, deadline);
                if(selesai) {
                    t.tandaiSelesai();
                }
                tasks.add(t);
            }
        } catch (Exception e) {
            System.out.println("gagal membaca file: " + e.getMessage());
        }
        return tasks;
    }

}
