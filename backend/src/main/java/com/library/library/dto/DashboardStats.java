package com.library.library.dto;

public class DashboardStats {
    private long totalBooks;
    private long totalStudents;
    private long totalCategories;
    private long issuedBooks;
    private long availableBooks;
    private long overdueBooks;

    public DashboardStats() {
    }

    public DashboardStats(long totalBooks, long totalStudents, long totalCategories, long issuedBooks, long availableBooks, long overdueBooks) {
        this.totalBooks = totalBooks;
        this.totalStudents = totalStudents;
        this.totalCategories = totalCategories;
        this.issuedBooks = issuedBooks;
        this.availableBooks = availableBooks;
        this.overdueBooks = overdueBooks;
    }

    public long getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(long totalBooks) {
        this.totalBooks = totalBooks;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(long totalCategories) {
        this.totalCategories = totalCategories;
    }

    public long getIssuedBooks() {
        return issuedBooks;
    }

    public void setIssuedBooks(long issuedBooks) {
        this.issuedBooks = issuedBooks;
    }

    public long getAvailableBooks() {
        return availableBooks;
    }

    public void setAvailableBooks(long availableBooks) {
        this.availableBooks = availableBooks;
    }

    public long getOverdueBooks() {
        return overdueBooks;
    }

    public void setOverdueBooks(long overdueBooks) {
        this.overdueBooks = overdueBooks;
    }
}
