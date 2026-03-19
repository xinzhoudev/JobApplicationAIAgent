package com.resumeagent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectsText {
    Map<String, Projects> map;
    public ProjectsText(){
        this.map = new HashMap<>();
    }
    String[] temp1 = {
        "Built with React (Vite) using frontend technologies (Router), handling four key routes: /login, /signup, /tasks, and 404 page.",
        "Implemented form validation, password encryption, and auth-based navigation control on login and signup pages.",
        "Designed the task UI using Shadcn UI + TailwindCSS. Structured code using Router-Controller-Provider pattern.",
        "Managed global state via Context API to keep authentication and task states consistent across components.",
        "Applied Mongoose schema validation to enforce field types, lengths, and required values in frontend development.",
        "Deployed the application on AWS EC2, configured DNS routing via Route53, and kept it running with PM2."
    };

    String[] temp2 = {
        "Implemented CRUD operations with RESTful APIs; handled data validation and error management using Mongoose.",
        "Sent and handled HTTP requests for product data from backend endpoints, combined front end with back end.",
        "Enabled image URL auto-fetch for product images and light/dark mode toggle using Chakra UI’s useColorMode.",
        "Deployed frontend and backend development code on Render cloud platform with environment variables securely managed."
    };

    String[] temp3 = {
        "Worked with LLMs including GPT-4, Claude, Gemini, LLaMA, DeepSeek, and Qwen for code optimization and RAG data processing.",
        "Automated company brochure generation using Python, Ollama, and GPT models with Markdown and prompt templates.",
        "Implemented Gradio for multi-model interaction, supporting image generation and a customizable AI chatbot.",
        "Leveraged HuggingFace API on Google Colab to benchmark open-source models for speech-to-text, achieving 80% accuracy improvement with large models.",
        "Optimized C++ code using GPT-4, Claude, and DeepSeek, improving execution efficiency by 60,000x.",
        "Applied Chroma and FAISS for RAG pipeline optimization, enabling semantic search and retrieval-augmented response generation.",
        "Fine-tuned LLMs with LoRA for Amazon product price prediction, improving accuracy by 24%."
    };

    String[] temp4 = {
        "Built feedforward neural networks from scratch with full backpropagation, achieving 84%+ accuracy via 5-fold cross-validation.",
        "Trained multi-class classifiers on Reuters Newswire (46 categories), reaching 92%+ validation accuracy and 99.9% top-3 accuracy.",
        "Developed regression models for Boston Housing price prediction, reducing validation MAE to 2.74 with RMSProp optimizer.",
        "Built CNN classifiers with VGG16 transfer learning and data augmentation, achieving 99%+ test accuracy on image datasets.",
        "Implemented LSTM, GRU, and Bidirectional RNN for sentiment analysis and climate time series forecasting (420,000+ data points).",
        "Integrated GloVe embeddings (100-dim, 6B tokens) into NLP pipelines, improving classification on limited training data.",
        "Combined 1D CNN with GRU for long-sequence time series prediction, reducing complexity while maintaining competitive MAE."
    };

    String[] temp5 = {
        "Built a full-stack email client with React (TypeScript) frontend and Node.js/Express backend, supporting full IMAP/SMTP email workflows including mailbox listing, message retrieval, compose, reply, and delete.",
        "Designed and implemented 8 RESTful API endpoints (GET/POST/DELETE) with Express, handling CORS middleware configuration and async error handling for production reliability.",
        "Integrated ImapFlow and Nodemailer libraries to establish real-time IMAP connections and SMTP message delivery, with mailbox locking to ensure thread-safe concurrent access.",
        "Built a persistent contact management system using NeDB embedded database, supporting full CRUD operations via Promise-based async API layer.",
        "Structured the codebase with strict TypeScript (strict mode, noUncheckedIndexedAccess) across both frontend and backend, enforcing type safety through shared interfaces (IMessage, IMailbox, IContact)",
        "Developed 7 modular React components with Material-UI, managing application state through unified event handlers and controlled form inputs for seamless user experience."
    };

    String[] temp6 = {
        "Designed a normalized 3-table relational schema (Students, Courses, Enrollments) in SQLite with composite primary keys, foreign key constraints, AUTOINCREMENT, and UNIQUE constraints to enforce data integrity.",
        "Built a desktop GUI application using Python Tkinter with 6 functional modules (add student, add course, enroll, query by course/student/day), integrating SQLite for persistent local storage via parameterized queries to prevent SQL injection.",
        "Wrote 50+ SQL queries across DML, DDL, and DQL operations, including multi-table JOINs (INNER, LEFT OUTER, SELF JOIN), UNION, correlated subqueries, and derived table subqueries against a normalized accounts payable database.",
        "Performed advanced aggregation and reporting using GROUP BY, HAVING, ROLLUP, and window functions (ROW_NUMBER, PARTITION BY), generating multi-level vendor payment and account balance summaries.",
        "Optimized query performance through index creation and subquery-based filtering, and executed full CRUD operations with cascading DELETE and conditional UPDATE with JOIN across related tables."
    };

    String[] temp7 = {
        "Built an end-to-end Java CLI agent that ingests a candidate's resume and job URL, using GPT-4o to generate a fully ATS-optimized resume and cover letter tailored to each job description.",
        "Designed a multi-stage AI pipeline covering JD extraction (Selenium), structured JSON generation (GPT-4o), HTML-to-PDF rendering (Chrome headless), and cover letter templating.",
        "Implemented an iterative PDF compression algorithm that auto-scales font and layout (100%→60%) with PDFBox page validation, guaranteeing single-page resume output.",
        "Built a BrowserAgent module that executes AI-generated form instructions (fill, select, upload, click) via Selenium to autonomously submit job applications, with human-in-the-loop fallback for CAPTCHAs.",
        "Maintained a ProjectsText registry of six pre-written, metrics-rich project descriptions; AI selects the most JD-relevant subset by name, eliminating hallucinated bullet points.",
        "Consumed OpenAI Chat Completions API with strict JSON-only prompts and Gson deserialization to parse nested response structures into typed Java objects.",
    };

    String[] temp8 = {
        "Tested a full-stack e-commerce platform (68,819 LOC, 514 Java classes) built with Spring Boot, MyBatis, and Docker.",
        "Applied equivalence partitioning and boundary value analysis to design 6 structured test cases for promotion product query methods.",
        "Modeled the order lifecycle with a Finite State Machine (FSM), deriving test cases for state, transition, and path coverage.",
        "Wrote JUnit 5 tests with @SpringBootTest, @Transactional, and @Rollback to validate DAO-layer batch inserts and Elasticsearch integration.",
        "Include Static Analyzer(PMD, GitHub CodeOL), Continuous Integration(GitHub Actions), Mockito, and Jacoco(white-box test)."
    };

    String[] temp9 = {
        "Built an Android app consuming TMDB REST API via Retrofit2 with Gson deserialization, displaying real-time movie details including title, rating, release date, and overview.",
        "Implemented top-rated movies list using RecyclerView with a custom ViewHolder adapter, loading poster images asynchronously with Picasso with loading/error placeholder handling.",
        "Designed multi-screen navigation with explicit Intents across MainActivity, MovieListActivity, and ProgramListActivity.",
        "Structured API integration with a dedicated MovieApiService interface, reusing a singleton Retrofit instance across activities for efficiency.",
        "Handled asynchronous API callbacks with enqueue(), logging errors on failure and updating UI on successful response.",
        "Modeled API responses with @SerializedName annotations in Movie and TopRatedResponse for clean JSON-to-object mapping."
    };

    public void setMap(){
        map.put("Task Management", 
        new Projects("Full-Stack Development Task Management(React + Node JS + MongoDB)", "May 2025 – Jul 2025", temp1));
        map.put("Business Product Management", 
        new Projects("Full-Stack Applications Business Product Management Web Apps", "Jun 2025 – Jul 2025", temp2));
        map.put("LLM Engineering", 
        new Projects("LLM Engineering for AI Model Optimization", "Apr 2025 – Jun 2025", temp3));
        map.put("Neural Network Programming", 
        new Projects("Neural Network & Deep Learning Programming", "Sep 2025 - Jan 2026", temp4));
        map.put("MailBag", 
        new Projects("MailBag – Full-Stack Email Client (React + Node.js + TypeScript)", "Jan 2026 - Mar 2026", temp5));
        map.put("Relational Database Design", 
        new Projects("Relational Database Design & Application Development (SQL + Python)", "Jan 2026 - Mar 2026", temp6));
        map.put("AI-Powered Resume Tailoring", 
        new Projects("AI-Powered Resume Tailoring & Auto-Application Agent(Java, Selenium, OpenAI API, PDFBox)", "Jan 2026 - Mar 2026", temp7));
        map.put("Professional Software Testing", 
        new Projects("Professional Software Testing – E-Commerce Platform (Java, JUnit 5, Spring Boot, MySQL)", "Jan 2026 - Mar 2026", temp8));
        map.put("Android Mobile Application", 
        new Projects("Movie Explorer – Android Mobile Application(Java, Android SDK, Retrofit2, RecyclerView, Picasso)", "Jan 2026 - Mar 2026", temp9));
    }

}

