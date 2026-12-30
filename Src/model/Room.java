package model;

public class Room {
    private int id;
    private String roomNumber;
    private String category;
    private double pricePerNight;
    private boolean available;

    public Room(int id, String roomNumber, String category, double pricePerNight, boolean available) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.available = available;
    }

    public int getId() { return id; }
    public String getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return available; }

    @Override
    public String toString() {
        return roomNumber + " (" + category + ") - " + pricePerNight + "/Night";
    }
}