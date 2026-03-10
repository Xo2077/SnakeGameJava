package snake;

// Represents the snake — handles movement, growth, and self-collision detection.

import java.util.ArrayList;
import java.util.List;

public class Snake {

    private List<Segment> segments;
    private Config.Direction direction;
    private Config.Direction nextDirection;
    private int score;

    public static class Segment {
        private int x;
        private int y;

        public Segment(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public void setX(int x) { this.x = x; }
        public void setY(int y) { this.y = y; }
    }

    public Snake() {
        segments = new ArrayList<>();
        reset();
    }

    public void reset() {
        segments.clear();
        int startX = Config.GRID_SIZE / 2;
        int startY = Config.GRID_SIZE / 2;
        for (int i = 0; i < Config.INITIAL_SNAKE_LENGTH; i++) {
            segments.add(new Segment(startX - i, startY));
        }
        direction = Config.Direction.RIGHT;
        nextDirection = Config.Direction.RIGHT;
        score = 0;
    }

    public boolean move() {
        if (!isOppositeDirection(nextDirection, direction)) {
            direction = nextDirection;
        }

        Segment head = segments.get(0);
        int newX = wrapPosition(head.getX() + direction.getDx(), Config.GRID_SIZE);
        int newY = wrapPosition(head.getY() + direction.getDy(), Config.GRID_SIZE);

        if (checkSelfCollision(newX, newY)) {
            return false;
        }

        segments.add(0, new Segment(newX, newY));
        return true;
    }

    private int wrapPosition(int pos, int max) {
        if (pos < 0) return max - 1;
        if (pos >= max) return 0;
        return pos;
    }

    private boolean checkSelfCollision(int x, int y) {
        for (int i = 0; i < segments.size() - 1; i++) {
            if (segments.get(i).getX() == x && segments.get(i).getY() == y) return true;
        }
        return false;
    }

    public void removeTail() {
        if (!segments.isEmpty()) {
            segments.remove(segments.size() - 1);
        }
    }

    private boolean isOppositeDirection(Config.Direction dir1, Config.Direction dir2) {
        return (dir1 == Config.Direction.UP    && dir2 == Config.Direction.DOWN)  ||
               (dir1 == Config.Direction.DOWN  && dir2 == Config.Direction.UP)    ||
               (dir1 == Config.Direction.LEFT  && dir2 == Config.Direction.RIGHT) ||
               (dir1 == Config.Direction.RIGHT && dir2 == Config.Direction.LEFT);
    }

    public Segment getHead() { return segments.get(0); }
    public List<Segment> getSegments() { return segments; }
    public Config.Direction getDirection() { return direction; }

    public void setDirection(Config.Direction direction) {
        if (!isOppositeDirection(direction, this.direction)) {
            this.nextDirection = direction;
        }
    }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public void addScore(int points) { this.score += points; }
    public int getLength() { return segments.size(); }

    public boolean isAt(int x, int y) {
        for (Segment segment : segments) {
            if (segment.getX() == x && segment.getY() == y) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Snake{length=" + segments.size() + ", direction=" + direction + ", score=" + score + "}";
    }
}
