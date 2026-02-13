package com.bryson.blog;

import com.bryson.blog.dao.CommentDAO;
import com.bryson.blog.dao.PostDAO;
import com.bryson.blog.dao.UserDAO;
import com.bryson.blog.model.Comment;
import com.bryson.blog.model.Post;
import com.bryson.blog.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class BlogApp {
    private static final UserDAO userDAO = new UserDAO();
    private static final PostDAO postDAO = new PostDAO();
    private static final CommentDAO commentDAO = new CommentDAO();
    private static final Scanner scanner = new Scanner(System.in);
    private static User currentUser = null;

    public static void main(String[] args) {
        com.bryson.blog.util.DatabaseUtil.initializeSchema();
        System.out.println("Welcome to Bryson's Blog Platform!");
        boolean running = true;
        while (running) {
            if (currentUser == null) {
                running = showGuestMenu();
            } else {
                running = showUserMenu();
            }
        }
        System.out.println("Goodbye!");
    }

    private static boolean showGuestMenu() {
        System.out.println("\n1. Login");
        System.out.println("2. Register");
        System.out.println("3. View All Posts");
        System.out.println("4. Exit");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1": login(); break;
            case "2": register(); break;
            case "3": viewAllPosts(); break;
            case "4": return false;
            default: System.out.println("Invalid option.");
        }
        return true;
    }

    private static boolean showUserMenu() {
        System.out.println("\nLogged in as: " + currentUser.getUsername());
        System.out.println("1. Create Post");
        System.out.println("2. View All Posts");
        System.out.println("3. My Posts");
        System.out.println("4. Logout");
        System.out.println("5. Exit");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1": createPost(); break;
            case "2": viewAllPosts(); break;
            case "3": viewMyPosts(); break;
            case "4": currentUser = null; break;
            case "5": return false;
            default: System.out.println("Invalid option.");
        }
        return true;
    }

    private static void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            Optional<User> user = userDAO.getUserByUsername(username);
            if (user.isPresent() && user.get().getPassword().equals(password)) {
                currentUser = user.get();
                System.out.println("Login successful!");
            } else {
                System.out.println("Invalid username or password.");
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private static void register() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();

        User user = new User(0, username, password, email);
        try {
            userDAO.createUser(user);
            System.out.println("Registration successful! You can now login.");
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
        }
    }

    private static void createPost() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Content: ");
        String content = scanner.nextLine();

        Post post = new Post(0, currentUser.getId(), currentUser.getUsername(), title, content, null);
        try {
            postDAO.createPost(post);
            System.out.println("Post created successfully!");
        } catch (SQLException e) {
            System.err.println("Error creating post: " + e.getMessage());
        }
    }

    private static void viewAllPosts() {
        while (true) {
            try {
                List<Post> posts = postDAO.getAllPosts();
                if (posts.isEmpty()) {
                    System.out.println("No posts found.");
                    return;
                }
                System.out.println("\n--- All Posts ---");
                for (int i = 0; i < posts.size(); i++) {
                    Post p = posts.get(i);
                    System.out.println((i + 1) + ". " + p.getTitle() + " (by " + p.getUsername() + ")");
                }
                System.out.print("Enter post number to view details (or 0 to return): ");
                String input = scanner.nextLine();
                int index = Integer.parseInt(input);
                if (index == 0) break;
                if (index > 0 && index <= posts.size()) {
                    viewPostDetails(posts.get(index - 1));
                } else {
                    System.out.println("Invalid post number.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void viewPostDetails(Post post) {
        System.out.println("\n--- " + post.getTitle() + " ---");
        System.out.println("Author: " + post.getUsername());
        System.out.println("Content: " + post.getContent());
        System.out.println("Posted on: " + post.getCreatedAt());
        
        try {
            List<Comment> comments = commentDAO.getCommentsByPostId(post.getId());
            System.out.println("\nComments:");
            if (comments.isEmpty()) {
                System.out.println("No comments yet.");
            } else {
                for (Comment c : comments) {
                    System.out.println("- " + c.getUsername() + ": " + c.getContent() + " (at " + c.getCreatedAt() + ")");
                }
            }

            if (currentUser != null) {
                System.out.print("\nAdd a comment? (y/n): ");
                if (scanner.nextLine().equalsIgnoreCase("y")) {
                    addComment(post.getId());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void addComment(int postId) {
        System.out.print("Comment: ");
        String content = scanner.nextLine();
        Comment comment = new Comment(0, postId, currentUser.getId(), null, content, null);
        try {
            commentDAO.createComment(comment);
            System.out.println("Comment added!");
        } catch (SQLException e) {
            System.err.println("Error adding comment: " + e.getMessage());
        }
    }

    private static void viewMyPosts() {
        while (true) {
            try {
                List<Post> posts = postDAO.getPostsByUserId(currentUser.getId());
                if (posts.isEmpty()) {
                    System.out.println("You haven't posted anything yet.");
                    return;
                }
                System.out.println("\n--- My Posts ---");
                for (int i = 0; i < posts.size(); i++) {
                    System.out.println((i + 1) + ". " + posts.get(i).getTitle());
                }
                System.out.print("Enter post number to manage (or 0 to return): ");
                String input = scanner.nextLine();
                int index = Integer.parseInt(input);
                if (index == 0) break;
                if (index > 0 && index <= posts.size()) {
                    manageMyPost(posts.get(index - 1));
                } else {
                    System.out.println("Invalid post number.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void manageMyPost(Post post) {
        System.out.println("\nSelected: " + post.getTitle());
        System.out.println("1. Edit");
        System.out.println("2. Delete");
        System.out.println("3. Back");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1":
                    System.out.print("New Title (leave blank to keep current): ");
                    String title = scanner.nextLine();
                    if (!title.isBlank()) post.setTitle(title);
                    System.out.print("New Content (leave blank to keep current): ");
                    String content = scanner.nextLine();
                    if (!content.isBlank()) post.setContent(content);
                    postDAO.updatePost(post);
                    System.out.println("Post updated!");
                    break;
                case "2":
                    System.out.print("Are you sure? (y/n): ");
                    if (scanner.nextLine().equalsIgnoreCase("y")) {
                        postDAO.deletePost(post.getId());
                        System.out.println("Post deleted.");
                    }
                    break;
                case "3": break;
                default: System.out.println("Invalid option.");
            }
        } catch (SQLException e) {
            System.err.println("Error managing post: " + e.getMessage());
        }
    }
}
