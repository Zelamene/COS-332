import java.util.*;
import java.io.*;

class Database {
    private ArrayList<Appointment> appointments = new ArrayList<>();
    private static final String FILE = "Appointments.txt";

    public Database() {
        loadFromFile();
    }

    public int size() {
        return appointments.size();
    }

    public void add(Appointment a) {
        appointments.add(a);
        saveToFile();
    }

    public Appointment delete(int index) {
        Appointment removed = appointments.remove(index);
        saveToFile();
        return removed;
    }

    public boolean editAppointment(int index, String date, String time,
            String person, String desc) {
        Appointment a = appointments.get(index);
        a.setDate(date);
        a.setTime(time);
        a.setPerson(person);
        a.setDescription(desc);
        saveToFile();
        return true;
    }

    public String displayAll() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < appointments.size(); i++) {
            sb.append("Index: ").append(i).append("\n");
            sb.append(appointments.get(i).toString());
        }
        return sb.toString();
    }

    public ArrayList<Appointment> searchByPerson(String person) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getPerson().equalsIgnoreCase(person)) {
                results.add(a);
            }
        }
        return results;
    }

    public ArrayList<Appointment> searchByTime(String time) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getTime().equals(time)) {
                results.add(a);
            }
        }
        return results;
    }

    public String getAppointmentString(int index) {
        if (index >= 0 && index < appointments.size()) {
            return "Current appointment:\n" + appointments.get(index).toString();
        }
        return null;
    }

    public ArrayList<Appointment> searchByTimeDate(String time, String date) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getTime().equals(time) && a.getDate().equals(date)) {
                results.add(a);
            }
        }
        return results;
    }

    public ArrayList<Appointment> searchByWord(String word) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getDescription().toLowerCase().contains(word.toLowerCase())) {
                results.add(a);
            }
        }
        return results;
    }

    public void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (Appointment a : appointments) {
                writer.println(a.getDate() + "|" + a.getTime() + "|" +
                        a.getPerson() + "|" + a.getDescription());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 4) {
                    appointments.add(new Appointment(p[0], p[1], p[2], p[3]));
                }
            }
        } catch (FileNotFoundException e) {
            // for 1st tumw run
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



public Appointment get(int index) {
    if (index >= 0 && index < appointments.size()) {
        return appointments.get(index);
    }
    return null;
}}