package com.hotel.reservation.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "reservation_user_id")
    private UserAccount user;

    @Column(name = "reservation_room")
    private String roomType;

    @Column(name = "reservation_from_date")
    private LocalDateTime checkInDate;

    @Column(name = "reservation_stay_days")
    private Integer stayDays;

    @Column(name = "reservation_num_of_rooms")
    private Integer numRooms;

    @Column(name = "reservation_num_of_persons")
    private Integer numPersons;

    @Column(name = "reservation_num_of_children")
    private Integer numChildren;

    @Column(name = "reservation_open_buffet")
    private String openBuffet; // "YES"/"NO"

    @Column(name = "reservation_price")
    private Integer totalPrice;

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public LocalDateTime getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDateTime checkInDate) { this.checkInDate = checkInDate; }
    public Integer getStayDays() { return stayDays; }
    public void setStayDays(Integer stayDays) { this.stayDays = stayDays; }
    public Integer getNumRooms() { return numRooms; }
    public void setNumRooms(Integer numRooms) { this.numRooms = numRooms; }
    public Integer getNumPersons() { return numPersons; }
    public void setNumPersons(Integer numPersons) { this.numPersons = numPersons; }
    public Integer getNumChildren() { return numChildren; }
    public void setNumChildren(Integer numChildren) { this.numChildren = numChildren; }
    public String getOpenBuffet() { return openBuffet; }
    public void setOpenBuffet(String openBuffet) { this.openBuffet = openBuffet; }
    public Integer getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Integer totalPrice) { this.totalPrice = totalPrice; }
}
