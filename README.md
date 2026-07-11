<div align="center">

# 🧠 DocumentMind

### *AI-Powered Intelligent Document Q&A System*

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.6-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.0-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-ai)
[![Ollama](https://img.shields.io/badge/Ollama-LLaMA%203.2-000000?style=for-the-badge&logo=meta&logoColor=white)](https://ollama.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

---

**Upload any PDF document → AI reads, understands & answers your questions instantly!**

*Built with Spring Boot + Spring AI + Ollama (100% Local & Private — No data sent to cloud)*

</div>

---

## 📌 Table of Contents

- [✨ Features](#-features)
- [🏗️ Architecture](#️-architecture)
- [📂 Project Structure](#-project-structure)
- [⚙️ Tech Stack](#️-tech-stack)
- [🚀 Getting Started](#-getting-started)
- [📡 API Endpoints](#-api-endpoints)
- [🔧 Configuration](#-configuration)
- [🤝 Contributing](#-contributing)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 📄 **PDF Upload & Parsing** | Upload any PDF document — text is extracted automatically using Apache PDFBox |
| 🧩 **Smart Chunking** | Documents are split into configurable overlapping chunks (512 tokens, 50 overlap) for better context |
| 🔢 **Vector Embeddings** | Each chunk is converted to embeddings using `nomic-embed-text` model via Ollama |
| 💬 **AI-Powered Q&A** | Ask natural language questions — powered by `LLaMA 3.2` running locally via Ollama |
| 🔒 **100% Private** | Everything runs locally — your documents never leave your machine |
| ⚡ **Rate Limiting** | Built-in rate limiter (10 requests/min) to prevent abuse |
| 🛡️ **Input Validation** | Robust request validation using Hibernate Validator |
| 🏗️ **Clean Architecture** | Well-structured MVC pattern with proper separation of concerns |

---

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────────────┐
│                      CLIENT (API)                        │
│                    POST /upload-pdf                       │
│                    POST /ask-question                     │
└──────────────┬───────────────────────┬───────────────────┘
               │                       │
               ▼                       ▼
┌──────────────────────┐  ┌──────────────────────────────┐
│   DocumentController │  │     QuestionController       │
└──────────┬───────────┘  └──────────────┬───────────────┘
           │                             │
           ▼                             ▼
┌──────────────────────┐  ┌──────────────────────────────┐
│   DocumentService    │  │     QuestionService          │
│                      │  │                              │
│  • Extract PDF text  │  │  • Find relevant chunks      │
│  • Chunk text        │  │  • Build prompt context      │
│  • Generate embeddings│  │  • Query LLaMA 3.2          │
│  • Store in DB       │  │  • Return AI answer          │
└──────────┬───────────┘  └──────────────┬───────────────┘
           │                             │
           ▼                             ▼
┌──────────────────────────────────────────────────────────┐
│                    MySQL Database                        │
│              (Documents + Chunk Embeddings)               │
└──────────────────────────────────────────────────────────┘
           │                             │
           ▼                             ▼
┌──────────────────────────────────────────────────────────┐
│                   Ollama (Local LLM)                     │
│         ┌─────────────────┐  ┌────────────────────┐     │
│         │  nomic-embed-text│  │    LLaMA 3.2      │     │
│         │  (Embeddings)   │  │    (Chat/Q&A)      │     │
│         └─────────────────┘  └────────────────────┘     │
└──────────────────────────────────────────────────────────┘
```

---

## 📂 Project Structure

```
DocumentMind/
├── src/main/java/com/docmind/
│   ├── Config/              # ⚙️  App configuration & rate limiting
│   ├── Controller/          # 🎯  REST API controllers
│   ├── Service/             # 🧠  Business logic (PDF parsing, AI Q&A)
│   ├── Dao/                 # 🗄️  Data Access Objects (JPA Repositories)
│   ├── model/               # 📦  Entity classes (Document, Chunk)
│   ├── dto/                 # 📨  Request/Response DTOs
│   ├── Exception/           # ❌  Custom exception handlers
│   └── demo/                # 🚀  Main application class
├── src/main/resources/
│   └── application.properties   # 🔧 App configuration
└── pom.xml                      # 📋 Maven dependencies
```

---

## ⚙️ Tech Stack

<div align="center">

| Layer | Technology | Purpose |
|:-----:|:----------:|:-------:|
| **Backend** | ![Java](https://img.shields.io/badge/Java_17-ED8B00?style=flat-square&logo=openjdk&logoColor=white) | Core language |
| **Framework** | ![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.3-6DB33F?style=flat-square&logo=spring-boot&logoColor=white) | Application framework |
| **AI Framework** | ![Spring AI](https://img.shields.io/badge/Spring_AI_1.0-6DB33F?style=flat-square&logo=spring&logoColor=white) | AI/LLM integration |
| **LLM** | ![Ollama](https://img.shields.io/badge/Ollama-000000?style=flat-square&logo=meta&logoColor=white) | Local LLM runtime |
| **Chat Model** | `LLaMA 3.2` | Question answering |
| **Embedding Model** | `nomic-embed-text` | Vector embeddings |
| **Database** | ![MySQL](https://img.shields.io/badge/MySQL_8-4479A1?style=flat-square&logo=mysql&logoColor=white) | Data persistence |
| **ORM** | ![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=flat-square&logo=hibernate&logoColor=white) | JPA/ORM |
| **PDF Parsing** | Apache PDFBox 3.0 | PDF text extraction |
| **Validation** | Hibernate Validator | Input validation |
| **Utility** | Lombok | Boilerplate reduction |

</div>

---

## 🚀 Getting Started

### Prerequisites

| Requirement | Version |
|-------------|---------|
| ☕ Java JDK | 17+ |
| 📦 Maven | 3.8+ |
| 🐬 MySQL | 8.0+ |
| 🦙 Ollama | Latest |

### 1️⃣ Install & Start Ollama

```bash
# Install Ollama (macOS/Linux)
curl -fsSL https://ollama.com/install.sh | sh

# Pull required models
ollama pull llama3.2
ollama pull nomic-embed-text

# Verify Ollama is running
ollama list
```

### 2️⃣ Setup MySQL Database

```bash
# Login to MySQL
mysql -u root -p

# Database will be auto-created (createDatabaseIfNotExist=true)
# Default DB name: docmind
```

### 3️⃣ Clone & Run the Application

```bash
# Clone the repository
git clone https://github.com/harsh589/DocumentMind.git
cd DocumentMind/DocumentMind

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### 4️⃣ Verify

```
✅ Server running at: http://localhost:3521
✅ Ollama running at: http://localhost:11434
```

---

## 📡 API Endpoints

### 📄 Upload a PDF Document

```http
POST /upload-pdf
Content-Type: multipart/form-data
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `file` | `MultipartFile` | The PDF file to upload |

**Example (cURL):**
```bash
curl -X POST http://localhost:3521/upload-pdf \
  -F "file=@/path/to/your/document.pdf"
```

**Response:**
```json
{
  "message": "Document uploaded and processed successfully",
  "documentId": 1,
  "totalChunks": 25
}
```

---

### 💬 Ask a Question

```http
POST /ask-question
Content-Type: application/json
```

**Request Body:**
```json
{
  "documentId": 1,
  "question": "What is this document about?"
}
```

**Example (cURL):**
```bash
curl -X POST http://localhost:3521/ask-question \
  -H "Content-Type: application/json" \
  -d '{"documentId": 1, "question": "Summarize the key points"}'
```

**Response:**
```json
{
  "answer": "Based on the document, the key points are...",
  "relevantChunks": 5
}
```

---

## 🔧 Configuration

All configuration is in `application.properties`:

```properties
# 🌐 Server
server.port=3521

# 🐬 MySQL Database
spring.datasource.url=jdbc:mysql://localhost:3306/docmind
spring.datasource.username=root
spring.datasource.password=root

# 🦙 Ollama - AI Models
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama3.2          # Chat model
spring.ai.ollama.embedding.model=nomic-embed-text     # Embedding model

# 📄 Document Processing
docmind.chunking.chunk-size=512       # Tokens per chunk
docmind.chunking.overlap=50           # Overlap between chunks

# ⚡ Rate Limiting
docmind.rate-limit.requests-per-minute=10
```

---

## 🔄 How It Works

```
📄 Upload PDF
     │
     ▼
🔍 Extract Text (PDFBox)
     │
     ▼
✂️  Split into Chunks (512 tokens, 50 overlap)
     │
     ▼
🔢 Generate Embeddings (nomic-embed-text)
     │
     ▼
💾 Store in MySQL
     │
     ▼
❓ User asks a Question
     │
     ▼
🔍 Find Similar Chunks (cosine similarity)
     │
     ▼
🧠 Send Context + Question to LLaMA 3.2
     │
     ▼
💬 Return AI-Generated Answer
```

---

## 🤝 Contributing

Contributions are welcome! 🎉

```bash
# 1. Fork the repo
# 2. Create your feature branch
git checkout -b feature/amazing-feature

# 3. Commit your changes
git commit -m '✨ Add amazing feature'

# 4. Push to the branch
git push origin feature/amazing-feature

# 5. Open a Pull Request
```

---

<div align="center">

### ⭐ Star this repo if you found it helpful!

**Made with ❤️ by [harsh589](https://github.com/harsh589)**

---

*DocumentMind — Your documents, your AI, your privacy.* 🔒

</div>
