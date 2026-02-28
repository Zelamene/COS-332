import java.util.*;
import java.io.*;

class Database {
private ArrayList<Appointment> appointments = new ArrayList<>();	private static final String FILE = "Appointments.txt";

	public Database() {
		loadFromFile();
	}

	public synchronized int size() {
		return appointments.size();
	}

	public synchronized void add(Appointment a) {
		appointments.add(a);
		saveToFile();
	}

	public synchronized Appointment delete(int index) {
		Appointment removed = appointments.remove(index);
		saveToFile();
		return removed;
	}

	public synchronized boolean editAppointment(int index, String date, String time,
	        String person, String desc) {
		Appointment a = appointments.get(index);
		a.setDate(date);
		a.setTime(time);
		a.setPerson(person);
		a.setDescription(desc);
		saveToFile();
		return true;
	}

	public  synchronized String displayAll() {
		  if (appointments.isEmpty()) return "";
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < appointments.size(); i++) {
        sb.append("Index: ").append(i).append("\r\n");
        sb.append("Date: ").append(appointments.get(i).getDate()).append("\r\n");
        sb.append("Time: ").append(appointments.get(i).getTime()).append("\r\n");
        sb.append("Person: ").append(appointments.get(i).getPerson()).append("\r\n");
        sb.append("Description: ").append(appointments.get(i).getDescription()).append("\r\n");
        sb.append("-------------------------------------------\r\n");
    }
    return sb.toString();
	}

	public synchronized ArrayList<Appointment> searchByPerson(String person) {
		ArrayList<Appointment> results = new ArrayList<>();
		for (Appointment a : appointments) {
			if (a.getPerson().equalsIgnoreCase(person)) {
				results.add(a);
			}
		}
		return results;
	}

	public synchronized ArrayList<Appointment> searchByTime(String time) {
		ArrayList<Appointment> results = new ArrayList<>();
		for (Appointment a : appointments) {
			if (a.getTime().equals(time)) {
				results.add(a);
			}
		}
		return results;
	}


	public synchronized ArrayList<Appointment> searchByWord(String word) {
		ArrayList<Appointment> results = new ArrayList<>();
		for (Appointment a : appointments) {
			if (a.getDescription().toLowerCase().contains(word.toLowerCase())) {
				results.add(a);
			}
		}
		return results;
	}

	public synchronized void saveToFile() {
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



	public synchronized Appointment get(int index) {
		if (index >= 0 && index < appointments.size()) {
			return appointments.get(index);
		}
		return null;
	}
}