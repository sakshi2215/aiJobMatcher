    package com.sakshi.aijobmatcher.controller;

    import com.sakshi.aijobmatcher.entity.Skill;
    import com.sakshi.aijobmatcher.repository.SkillRepository;
    import lombok.RequiredArgsConstructor;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    import java.util.List;

    @RestController
    @RequestMapping("/skills")
    @RequiredArgsConstructor
    public class SkillController {

        private final SkillRepository skillRepository;


        @GetMapping
        public List<Skill> getSkills() {
            return  skillRepository.findAll();
        }
    }
