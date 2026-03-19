package com.resumeagent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GptClient {

    private static final String MODEL   = "gpt-4o";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final String apiKey;
    private final String baseUrl;
    private final OkHttpClient http;
    private final Gson gson;

    public GptClient(String apiKey, String baseUrl) {
        this.apiKey  = apiKey;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.http    = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60,  TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    public void analyzeAndGenerate(String resumeText, String jdText, String jobUrl)
            throws Exception {

        System.out.println("\nGPT is analyzing the resume...");

        ProjectsText pt = new ProjectsText();
        pt.setMap();

        String resumeTrunc = resumeText.length() > 3000
                ? resumeText.substring(0, 3000) : resumeText;
        String jdTrunc = jdText.length() > 2000
                ? jdText.substring(0, 2000) : jdText;

        String userPrompt = String.format("""
                Analyze the following resume and job description, then tailor the resume AND generate a cover letter accordingly.
                Important requirements:
                - Prioritize content that closely matches the Job Description to pass ATS (Applicant Tracking System) screening.
                - At least four different Projects
                - The Projects section must contain ONLY these exact projects from the original resume:
                        1. Task Management
                        2. Business Product Management
                        3. LLM Engineering
                        4. Neural Network Programming
                        5. MailBag
                        6. Relational Database Design
                        7. AI-Powered Resume Tailoring
                        8. Professional Software Testing
                        9. Android Mobile Application

                === Resume ===
                %s

                === Job Description (JD) ===
                %s

                === Application URL ===
                %s

                Return ONLY a JSON object. No extra text, no markdown code blocks, no explanation.
                Use this exact format:
                {
                  "RelevantCoursework": ["course1", "course2"], //Choose at least 3 courses from the original resume that are most relevant to the JD.
                  "ProfessionalSummary": ["bullet1", "bullet2"], //A tailored 1-2 sentence summary highlighting experience and skills most relevant to this role
                  "Skills": ["skill1", "skill2", "skill3"], // At least thirteen skills from the original resume.
                  "WorkExperience": [ // Return ONLY ONE work experience entry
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
                    }
                  ],
                  "CoverLetter": {
                    "COMPANY_NAME":          "Full company name and department",
                    "COMPANY_ADDRESS":       "Company address, never leave this blank",
                    "RECRUITER_NAME":        "The hiring manager's name or recruiting team title. Search the company's LinkedIn or careers page for the recruiter's name. If no specific name is found, use a role-based title such as 'Engineering Hiring Team' or 'Talent Acquisition Team'. NEVER return 'N/A' or leave this blank.",
                    "SHORT_COMPANY_NAME":    "Short company name only",
                    "OPENING_PARAGRAPH":     "One sentence stating the position being applied for.",
                    "BACKGROUND_PARAGRAPH":  "2-3 sentences on candidate background relevant to JD. Mention Master's at UCI.",
                    "BULLET_POINTS":         "3-4 bullet points starting with • highlighting skills matching the JD.",
                    "CLOSING_PARAGRAPH":     "One sentence expressing enthusiasm and looking forward to discussing the role."
                  },
                  "ResumeName": {
                    "name": "For example: XinZhou_CompanyName_PositionName, please give me the specific position name rather than intern instead.
                  }
                }
                """, resumeTrunc, jdTrunc, jobUrl);

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 5000);

        JsonArray messages = new JsonArray();

        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content",
                "You are a professional resume tailoring AI. You only return valid JSON data. " +
                "No extra text, no markdown, no code blocks, no explanations. Just raw JSON.");
        messages.add(systemMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userPrompt);
        messages.add(userMsg);

        body.add("messages", messages);

        String endpoint = baseUrl + "chat/completions";

        Request request = new Request.Builder()
                .url(endpoint)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(body), JSON))
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String err = response.body() != null
                        ? new String(response.body().bytes(), java.nio.charset.StandardCharsets.UTF_8)
                        : "(Empty)";
                throw new IOException("API Request Failed " + response.code() + ": " + err);
            }

            String responseBody = new String(
                    response.body().bytes(),
                    java.nio.charset.StandardCharsets.UTF_8
            );

            // 解析响应：choices[0].message.content
            JsonObject responseJson = JsonParser.parseString(responseBody).getAsJsonObject();
            String content = responseJson
                .getAsJsonArray("choices")
                .get(0).getAsJsonObject()
                .getAsJsonObject("message")
                .get("content").getAsString();
            JsonObject resultJson = JsonParser.parseString(content).getAsJsonObject();
            System.out.println(resultJson);

            JsonArray relevantCoursework = resultJson.getAsJsonArray("RelevantCoursework");
            List<String> RelevantCoursework = new ArrayList<>();
            for(JsonElement e1: relevantCoursework){
                RelevantCoursework.add(e1.getAsString());
            }
            System.out.println("RelevantCoursework Successfully");
            JsonArray professionalSummary = resultJson.getAsJsonArray("ProfessionalSummary");
            List<String> ProfessionalSummary = new ArrayList<>();
            for(JsonElement e1: professionalSummary){
                ProfessionalSummary.add(e1.getAsString());
            }
            System.out.println("ProfessionalSummary Successfully");
            JsonArray skills = resultJson.getAsJsonArray("Skills");
            List<String> Skills = new ArrayList<>();
            for(JsonElement e1: skills){
                Skills.add(e1.getAsString());
            }
            System.out.println("Skills Successfully");
            JsonArray workExperience = resultJson.getAsJsonArray("WorkExperience");
            WorkExperience WorkExperience = gson.fromJson(workExperience.get(0), WorkExperience.class);
            System.out.println("WorkExperience Successfully");

            // read the suggested file name;
            JsonObject resumeName = resultJson.getAsJsonObject("ResumeName");
            String ResumeName = resumeName.get("name").getAsString(); 

            JsonArray projects = resultJson.getAsJsonArray("Projects");
            System.out.println("Read Json Successfully");
            List<Projects> ProjectsList = new ArrayList<>();
            for(int i =0; i < projects.size(); i++){
                System.out.println(projects.get(i).getAsJsonObject().get("name").getAsString());
                Projects proTemp = new Projects(pt.map.get(projects.get(i).getAsJsonObject().get("name").getAsString()).name, 
                                                pt.map.get(projects.get(i).getAsJsonObject().get("name").getAsString()).duration, 
                                                pt.map.get(projects.get(i).getAsJsonObject().get("name").getAsString()).description);
                ProjectsList.add(proTemp);
            }
            System.out.println("Read Json Successfully");
            AnalysisResult result = new AnalysisResult(RelevantCoursework, ProfessionalSummary, Skills, WorkExperience, ProjectsList);
            String html = result.toHtml();
            Files.writeString(Paths.get(ResumeName + ".html"), html, StandardCharsets.UTF_8);
            HtmlToPdf.convertSinglePage(ResumeName + ".html", ResumeName + ".pdf");
            System.out.println("generate the tailored resume successfully.");

            JsonObject clFields = resultJson.getAsJsonObject("CoverLetter");
            CoverLetterGenerator clg = new CoverLetterGenerator(apiKey, baseUrl);
            clg.generateFromFields(clFields, ResumeName + "_CV.txt");

            // write the JD into the hareware.
            Files.writeString(Paths.get("resource/JobDescription/" + ResumeName + ".txt"), jobUrl + "/n" + jdText, StandardCharsets.UTF_8);
        }
    }

    private static String getStr(JsonObject obj, String key, String fallback) {
        return obj.has(key) && !obj.get(key).isJsonNull()
                ? obj.get(key).getAsString() : fallback;
    }
}
