
package academic_learning_system.service;

import academic_learning_system.entity.Question;
import academic_learning_system.entity.QuestionOption;
import academic_learning_system.entity.Topic;

import academic_learning_system.repository.QuestionRepository;
import academic_learning_system.repository.QuestionOptionRepository;
import academic_learning_system.repository.TopicRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final TopicRepository topicRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            QuestionOptionRepository optionRepository,
            TopicRepository topicRepository) {

        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.topicRepository = topicRepository;
    }

    // Add a new MCQ question
    @Transactional
    public Question addQuestion(
            Long topicId,
            String questionText,
            String explanation,
            List<String> optionTexts,
            int correctOptionIndex) {

        validateQuestion(
                questionText, explanation,
                optionTexts, correctOptionIndex
        );

        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Topic not found.")
                );

        Question question = new Question();
        question.setTopic(topic);
        question.setQuestionText(questionText.trim());
        question.setExplanation(explanation.trim());

        Question savedQuestion = questionRepository.save(question);

        saveOptions(savedQuestion, optionTexts, correctOptionIndex);

        return savedQuestion;
    }

    // Get all questions
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    // Get options belonging to a question
    public List<QuestionOption> getOptions(Question question) {
        return optionRepository.findByQuestionOrderByIdAsc(question);
    }

    // Get a question by ID
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found.")
                );
    }

    // Update an existing question
    @Transactional
    public Question updateQuestion(
            Long id,
            Long topicId,
            String questionText,
            String explanation,
            List<String> optionTexts,
            int correctOptionIndex) {

        validateQuestion(
                questionText, explanation,
                optionTexts, correctOptionIndex
        );

        Question question = getQuestionById(id);

        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Topic not found.")
                );

        question.setTopic(topic);
        question.setQuestionText(questionText.trim());
        question.setExplanation(explanation.trim());

        Question updatedQuestion = questionRepository.save(question);

        optionRepository.deleteByQuestion(question);

        saveOptions(question, optionTexts, correctOptionIndex);

        return updatedQuestion;
    }

    // Delete a question and its options
    @Transactional
    public void deleteQuestion(Long id) {

        Question question = getQuestionById(id);

        optionRepository.deleteByQuestion(question);

        questionRepository.delete(question);
    }

    // Save four answer options
    private void saveOptions(
            Question question,
            List<String> optionTexts,
            int correctOptionIndex) {

        for (int i = 0; i < 4; i++) {

            QuestionOption option = new QuestionOption();

            option.setQuestion(question);
            option.setOptionText(optionTexts.get(i).trim());
            option.setCorrect(i == correctOptionIndex);

            optionRepository.save(option);
        }
    }

    // Validate question details
    private void validateQuestion(
            String questionText,
            String explanation,
            List<String> optionTexts,
            int correctOptionIndex) {

        if (questionText == null || questionText.isBlank()) {
            throw new IllegalArgumentException(
                    "Question text is required."
            );
        }

        if (questionText.length() > 1000) {
            throw new IllegalArgumentException(
                    "Question text cannot exceed 1000 characters."
            );
        }

        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException(
                    "Explanation is required."
            );
        }

        if (explanation.length() > 1000) {
            throw new IllegalArgumentException(
                    "Explanation cannot exceed 1000 characters."
            );
        }

        if (optionTexts == null || optionTexts.size() != 4) {
            throw new IllegalArgumentException(
                    "Exactly four options are required."
            );
        }

        for (String option : optionTexts) {

            if (option == null || option.isBlank()) {
                throw new IllegalArgumentException(
                        "All four options must be filled."
                );
            }

            if (option.length() > 500) {
                throw new IllegalArgumentException(
                        "Each option cannot exceed 500 characters."
                );
            }
        }

        if (optionTexts.stream().map(String::trim).distinct().count() != 4) {
            throw new IllegalArgumentException(
                    "All four options must be different."
            );
        }

        if (correctOptionIndex < 0 || correctOptionIndex > 3) {
            throw new IllegalArgumentException(
                    "Select exactly one correct answer."
            );
        }
    }
}
