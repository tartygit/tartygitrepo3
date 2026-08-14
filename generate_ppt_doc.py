import pptx
from pptx import Presentation
from pptx.util import Inches, Pt

prs = Presentation()

# Slide 1: Title
slide_layout = prs.slide_layouts[0]
slide = prs.slides.add_slide(slide_layout)
title = slide.shapes.title
subtitle = slide.placeholders[1]
title.text = "Software Development Document Environment"
subtitle.text = "Enterprise SDM Platform Architecture & AI Multi-Agent Walkthrough"

# Slide 2: Core Architecture
slide_layout = prs.slide_layouts[1]
slide = prs.slides.add_slide(slide_layout)
title = slide.shapes.title
title.text = "Core Technology Stack & Architecture"
content = slide.placeholders[1]
tf = content.text_frame
tf.text = "Key Components:"
tf.add_paragraph().text = "• Java 21 & Spring Boot 3.2.3 with Maven packaging"
tf.add_paragraph().text = "• Multi-DB Support: Oracle, PostgreSQL, SQL Server & H2"
tf.add_paragraph().text = "• Folder Watcher Service & Extensible Document Handlers (Excel, Word, PPT, XML, PDF)"
tf.add_paragraph().text = "• Maker-Checker Approval Workflow with Full Audit Logging"
tf.add_paragraph().text = "• Security: Configurable LDAP Active Directory & Local DB Auth"

# Slide 3: Multi-Agent AI
slide = prs.slides.add_slide(slide_layout)
title = slide.shapes.title
title.text = "Anthropic-Style AI Multi-Agent RAG Engine"
content = slide.placeholders[1]
tf = content.text_frame
tf.text = "4 Specialized AI Agents:"
tf.add_paragraph().text = "1. ProcessorAgent: Ingests documents and extracts facts"
tf.add_paragraph().text = "2. DrafterAgent: Synthesizes technical recommendations"
tf.add_paragraph().text = "3. ReviewerAgent: Enforces hard gates and sign-offs"
tf.add_paragraph().text = "4. LogReviewerAgent: Audits system execution traces"

prs.save("docs/Software_Development_Document_Environment_Presentation.pptx")
print("PowerPoint presentation generated successfully.")
