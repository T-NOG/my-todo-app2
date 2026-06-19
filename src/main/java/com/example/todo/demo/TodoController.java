package com.example.todo;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Controller
@RequestMapping("/")
public class TodoController {

    private final TodoRepository todoRepository;

    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // 一覧表示
    @GetMapping
    public String index(Model model) {
        model.addAttribute("todos", todoRepository.findAll());
        model.addAttribute("newTodo", new Todo());
        return "index";
    }

    // タスク追加
    @PostMapping("/add")
    public String addTodo(@ModelAttribute Todo todo) {
        if (todo.getTitle() != null && !todo.getTitle().trim().isEmpty()) {
            todo.setCreatedAt(LocalDateTime.now()); // 登録日時のスタンプ
            todoRepository.save(todo);
        }
        return "redirect:/";
    }

    // 完了予定日の設定
    @PostMapping("/set-duedate/{id}")
    public String setDueDate(@PathVariable Long id, 
                             @RequestParam("dueDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {
        Optional<Todo> optionalTodo = todoRepository.findById(id);
        if (optionalTodo.isPresent()) {
            Todo todo = optionalTodo.get();
            todo.setDueDate(dueDate);
            todoRepository.save(todo);
        }
        return "redirect:/";
    }

    // タスク完了（リードタイム計算）
    @PostMapping("/complete/{id}")
    public String completeTodo(@PathVariable Long id, 
                               @RequestParam("completedAt") String completedAtStr) { // いったんStringで受ける
        Optional<Todo> optionalTodo = todoRepository.findById(id);
        if (optionalTodo.isPresent() && completedAtStr != null && !completedAtStr.isEmpty()) {
            Todo todo = optionalTodo.get();
        
            // String を LocalDate に変換
            LocalDate completedAt = LocalDate.parse(completedAtStr);
            todo.setCompletedAt(completedAt);

            // リードタイム計算 (登録日時 から 完了日 00:00 までの差分)
            LocalDateTime completedDateTime = completedAt.atStartOfDay();
            Duration duration = Duration.between(todo.getCreatedAt(), completedDateTime);

            long totalHours = duration.toHours();
            if (totalHours < 0) {
                todo.setLeadTime("0日0時間 (完了日が登録日より前です)");
            } else {
                long days = totalHours / 24;
                long hours = totalHours % 24;
                todo.setLeadTime(days + "日" + hours + "時間");
            }
    
            todoRepository.save(todo);
        }
        return "redirect:/";
    }
    // タスク削除
    @PostMapping("/delete/{id}")
    public String deleteTodo(@PathVariable Long id) {
        todoRepository.deleteById(id);
        return "redirect:/";
    }
}