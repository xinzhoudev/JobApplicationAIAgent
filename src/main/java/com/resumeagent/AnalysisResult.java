package com.resumeagent;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Claude 返回的分析结果
 */

/*
 * {
                  "ProfessionalSummary": "A tailored 3-4 sentence summary highlighting experience and skills most relevant to this role",
                  "Skills": ["skill1", "skill2", "skill3"],
                  "WorkExperience": [
                    {
                      "company": "Company Name",
                      "title": "Job Title",
                      "duration": "Start - End",
                      "bullets": [
                        "Rewritten bullet point tailored to match the JD requirements",
                        "Quantified achievement relevant to this role"
                      ]
                    }
                  ],
                  "Projects": [
                    {
                      "name": "Project Name",
                      "duration": "Start - End",
                      "description": [
                      "Rewritten bullet point tailored to match the JD requirements",
                      "quantified achievement relavent to this role if possible."
                      ],
                      "technologies": ["tech1", "tech2"]
                    }
                  ]
                }
 * 
 */


public class AnalysisResult {

    List<String> RelevantCoursework;
    List<String> ProfessionalSummary;
    List<String> Skills;
    WorkExperience WorkExperience;
    List<Projects> Pro;

    public AnalysisResult(List<String> RelevantCoursework,
                          List<String> ProfessionalSummary, 
                          List<String> Skills, 
                          WorkExperience WorkExperience, 
                          List<Projects> projects){
        this.RelevantCoursework = new ArrayList<>(RelevantCoursework);
        this.ProfessionalSummary = new ArrayList<>(ProfessionalSummary);
        this.Skills = new ArrayList<>(Skills);
        this.WorkExperience = WorkExperience;
        this.Pro = projects;
    }

    public void getOutput(){
        System.out.println(ProfessionalSummary);
        System.out.println(Skills);
        WorkExperience.getContent();
        for(Projects p: Pro){
            p.getContent();
        }
    }

    private String loadTemplate() throws IOException {
        InputStream is = getClass().getResourceAsStream("/resume_template.html");
        if (is != null) return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        return Files.readString(Paths.get("resume_template.html"), StandardCharsets.UTF_8);
    }

    public String toHtml() throws IOException {
        // RelevatnCoursework.
        StringBuilder relCourse = new StringBuilder();
        for(String rc: RelevantCoursework){
            relCourse.append(rc).append(", ");
        }
        relCourse.delete(relCourse.length() - 2, relCourse.length());

        // ProfessionalSummary.
        StringBuilder proSum = new StringBuilder();
        for(String ps: ProfessionalSummary){
            proSum.append("<li>").append(ps).append("</li>");
        }

        // Skills
        StringBuilder skillsHtml = new StringBuilder();
        skillsHtml.append("<li>");
        for (String skill : Skills) {
            skillsHtml.append(skill).append(", ");
        }
        skillsHtml.delete(skillsHtml.length() - 2, skillsHtml.length());
        skillsHtml.append("</li>");

        // WorkExperience
        StringBuilder workHtml = new StringBuilder();
        workHtml.append("<div class='entry'>")
                .append("<div class='entry-header'>")
                .append("<span class='entry-org'>").append(WorkExperience.company).append("</span>")
                .append(" • <span class='entry-role'>").append(WorkExperience.title).append("</span>")
                .append("<span class='entry-date'>").append(WorkExperience.duration).append("</span>")
                .append("</div><ul>");
        for (String bullet : WorkExperience.bullets) {
            workHtml.append("<li>").append(bullet).append("</li>");
        }
        workHtml.append("</ul></div>");

        // Projects
        StringBuilder projHtml = new StringBuilder();
        for (Projects p : Pro) {
            projHtml.append("<div class='entry'>")
                    .append("<div class='entry-header'>")
                    .append("<span class='entry-org'>").append(p.name).append("</span>")
                    .append("<span class='entry-date'>").append(p.duration).append("</span>")
                    .append("</div><ul>");
            for (String desc : p.description) {
                projHtml.append("<li>").append(desc).append("</li>");
            }
            projHtml.append("</ul></div>");
        }
        System.out.println("Create the template is OK");
        // fill in the template.
        String template = loadTemplate(); // read resume_template.html
        System.out.println("Load the template is OK");
        return template
                .replace("{{RELEVANT_COURSEWORK}}", relCourse)
                .replace("{{SUMMARY_BULLETS}}",  proSum)
                .replace("{{SKILLS_BULLETS}}", skillsHtml)
                .replace("{{WORK_ENTRIES}}", workHtml)
                .replace("{{PROJECT_ENTRIES}}", projHtml);
}



}

class WorkExperience{
    String company;
    String title;
    String duration;
    List<String> bullets;

    public WorkExperience(String company, String title, String duration, List<String> bullets){
        this.company = company;
        this.title = title;
        this.duration = duration;
        this.bullets = new ArrayList<>(bullets);
    }

    public void getContent(){
        System.out.println(company);
        System.out.println(title);
        System.out.println(duration);
        System.out.println(bullets);
    }
}

class Projects{
    String name;
    String duration;
    String[] description;

    public Projects(String name, String duration, String[] description){
        this.name = name;
        this.duration = duration;
        this.description = description;
    }

    public void getContent(){
        System.out.println(name);
        System.out.println(duration);
        System.out.println(description);
    }

}
