
package academic_learning_system.service;

import academic_learning_system.entity.Topic;
import academic_learning_system.repository.TopicRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TopicService {

    private final TopicRepository topicRepository;

    public TopicService(TopicRepository topicRepository) {
        this.topicRepository = topicRepository;
    }

    // Add a new topic
    public Topic addTopic(Topic topic) {

        if (topicRepository.existsByTitle(topic.getTitle())) {
            throw new IllegalArgumentException(
                    "A topic with this title already exists."
            );
        }

        return topicRepository.save(topic);
    }

    // View all topics
    public List<Topic> getAllTopics() {

        return topicRepository.findAll();
    }

    // Find topic by ID
    public Topic getTopicById(Long id) {

        return topicRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Topic not found."
                        )
                );
    }

    // Update an existing topic
    public Topic updateTopic(Long id, Topic updatedTopic) {

        Topic existingTopic = getTopicById(id);

        if (!existingTopic.getTitle().equals(updatedTopic.getTitle())
                && topicRepository.existsByTitle(updatedTopic.getTitle())) {

            throw new IllegalArgumentException(
                    "A topic with this title already exists."
            );
        }

        existingTopic.setTitle(updatedTopic.getTitle());
        existingTopic.setDescription(updatedTopic.getDescription());

        return topicRepository.save(existingTopic);
    }

    // Delete a topic
    public void deleteTopic(Long id) {

        Topic topic = getTopicById(id);

        topicRepository.delete(topic);
    }
}
