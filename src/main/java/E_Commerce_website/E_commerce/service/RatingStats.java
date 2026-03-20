package E_Commerce_website.E_commerce.service;

public class RatingStats {
 private long count;
 private double percent;

 public RatingStats(long count, double percent) {
     this.count = count;
     this.percent = percent;
 }

 public long getCount() {
     return count;
 }

 public double getPercent() {
     return percent;
 }
}

