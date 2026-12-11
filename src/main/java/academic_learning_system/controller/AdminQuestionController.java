
package academic_learning_system.controller;

import academic_learning_system.entity.Question;
import academic_learning_system.repository.TopicRepository;
import academic_learning_system.service.QuestionService;

import academic_learning_system.entity.QuestionOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/questions")
public class AdminQuestionController {

    private final QuestionService questionService;
    private final TopicRepository topicRepository;

    public AdminQuestionController(
            QuestionService questionService,
            TopicRepository topicRepository) {

        this.questionService = questionService;
        this.topicRepository = topicRepository;
    }

    // Check administrator access
    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    // Display all questions
    @GetMapping
    public String showQuestions(
        HttpSession session,
        Model model) {

    if (!isAdmin(session)) {
        return "redirect:/login";
    }

    List<Question> questions =
            questionService.getAllQuestions();

    Map<Long, List<QuestionOption>> optionsByQuestion =
            new HashMap<>();

    for (Question question : questions) {
        optionsByQuestion.put(
                question.getId(),
                questionService.getOptions(question)
        );
    }

    model.addAttribute("questions", questions);
    model.addAttribute("optionsByQuestion", optionsByQuestion);

    return "admin-questions";
    }

    // Display add question form
    @GetMapping("/new")
    public String showAddForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute("topics", topicRepository.findAll());

        return "admin-question-form";
    }

    // Save a new question
    @PostMapping("/save")
    public String saveQuestion(
            @RequestParam Long topicId,
            @RequestParam String questionText,
            @RequestParam String explanation,
            @RequestParam String option1,
            @RequestParam String option2,
            @RequestParam String option3,
            @RequestParam String option4,
            @RequestParam int correctOptionIndex,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            questionService.addQuestion(
                    topicId,
                    questionText,
                    explanation,
                    java.util.List.of(
                            option1, option2, option3, option4
                    ),
                    correctOptionIndex
            );

            return "redirect:/admin/questions";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("topics", topicRepository.findAll());

            return "admin-question-form";
        }
    }

    // Display edit question form
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            Question question = questionService.getQuestionById(id);

            model.addAttribute("question", question);
            model.addAttribute(
                    "options",
                    questionService.getOptions(question)
            );
            model.addAttribute("topics", topicRepository.findAll());

            return "admin-question-form";

        } catch (IllegalArgumentException e) {
            return "redirect:/admin/questions";
        }
    }

    // Update an existing question
    @PostMapping("/update/{id}")
    public String updateQuestion(
            @PathVariable Long id,
            @RequestParam Long topicId,
            @RequestParam String questionText,
            @RequestParam String explanation,
            @RequestParam String option1,
            @RequestParam String option2,
            @RequestParam String option3,
            @RequestParam String option4,
            @RequestParam int correctOptionIndex,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            questionService.updateQuestion(
                    id,
                    topicId,
                    questionText,
                    explanation,
                    java.util.List.of(
                            option1, option2, option3, option4
                    ),
                    correctOptionIndex
            );

            return "redirect:/admin/questions";

        } catch (IllegalArgumentException e) {

            Question question = questionService.getQuestionById(id);

            model.addAttribute("question", question);
            model.addAttribute(
                    "options",
                    questionService.getOptions(question)
            );
            model.addAttribute("topics", topicRepository.findAll());
            model.addAttribute("error", e.getMessage());

            return "admin-question-form";
        }
    }

    // Delete a question
    @PostMapping("/delete/{id}")
    public String deleteQuestion(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            questionService.deleteQuestion(id);
        } catch (IllegalArgumentException e) {
            // Question may already have been deleted.
        }

        return "redirect:/admin/questions";
    }
}
