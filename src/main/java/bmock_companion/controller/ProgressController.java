package bmock_companion.controller;

import bmock_companion.model.AttemptAnswer;
import bmock_companion.model.Progress;
import bmock_companion.model.Question;
import bmock_companion.model.User;
import bmock_companion.repository.AttemptAnswerRepository;
import bmock_companion.repository.ProgressRepository;
import bmock_companion.repository.QuestionRepository;
import bmock_companion.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/progress")
public class ProgressController {

    private final UserRepository userRepo;
    private final ProgressRepository progressRepo;
    private final AttemptAnswerRepository attemptRepo; 

    public ProgressController(UserRepository userRepo,
                              ProgressRepository progressRepo,
                              AttemptAnswerRepository attemptRepo) {

                this.userRepo = userRepo;
                this.progressRepo = progressRepo;
                this.attemptRepo = attemptRepo;

                              }
    
    @GetMapping
    public String show(@RequestParam(defaultValue = "en") String lang,
                                     Authentication auth,
                                     Model model) {
        final String language = "or".equals(lang) ? "or" : "en";

        User user = userRepo.findByPhone(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        List<Progress> attempts = new ArrayList<>();
        for (Progress p : progressRepo.findAll()) {
            if (p.getUser() != null && user.getId().equals(p.getUser().getId())){
                attempts.add(p);
            }
        }
        attempts.sort((a, b) -> b.getCompletedAt().compareTo(a.getCompletedAt()));
        long passedCount = attempts.stream().filter(Progress::isPassed).count();

        Map<Long, int[]> stats = new LinkedHashMap<>();
        Map<Long, Question> byId = new HashMap<>();
        for (AttemptAnswer a : attemptRepo.findByProgress_User_Id(user.getId())) {
            Long qid = a.getQuestion().getId();
            byId.put(qid, a.getQuestion());
            int[] s = stats.computeIfAbsent(qid, k -> new int[2]);
            s[1]++;
            if (!a.isCorrect()) {
                s[0]++;
            }
        }

        List<Map<String, Object>> weak = new ArrayList<>();
        for (Map.Entry<Long, int[]> e : stats.entrySet()) {
            int[] s = e.getValue();
            if (s[0] > 0) {
                Question q = byId.get(e.getKey());
                boolean odia = "or".equals(language) && q.getTextOr() != null && !q.getTextOr().isEmpty();
                Map<String, Object> row = new HashMap<>();
                row.put("question", odia ? q.getTextOr() : q.getTextEn());
                row.put("wrong", s[0]);
                row.put("total", s[1]);
                weak.add(row);
            }
        }
        weak.sort((a, b) -> ((Integer) b.get("wrong")).compareTo((Integer) a.get("wrong")));
        List<Map<String, Object>> top = weak.size() > 5 ? new ArrayList<>(weak.subList(0, 5)) : weak;

        model.addAttribute("attempts", attempts);0
        model.addAttribute("passedCount", passedCount);
        model.addAttribute("weak", top);
        model.addAttribute("lang", language);
        return "progress";
    }



                             

    
}
