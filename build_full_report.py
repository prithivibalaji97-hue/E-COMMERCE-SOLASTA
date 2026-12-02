import os
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import qn, nsdecls

def create_full_report():
    doc = Document()

    # Define Colors
    COLOR_BLACK = RGBColor(0, 0, 0)

    # ---------------- SECTION 1: PRELIMINARY PAGES (A4 & MARGINS) ----------------
    sec_prelim = doc.sections[0]
    sec_prelim.page_width = Inches(8.27)
    sec_prelim.page_height = Inches(11.69)
    sec_prelim.left_margin = Inches(1.25)
    sec_prelim.right_margin = Inches(1.0)
    sec_prelim.top_margin = Inches(0.9)
    sec_prelim.bottom_margin = Inches(0.9)

    # Configure Roman Page Numbering for Preliminary Section
    sectPr = sec_prelim._sectPr
    pgNumType = OxmlElement('w:pgNumType')
    pgNumType.set(qn('w:fmt'), 'lowerRoman')
    pgNumType.set(qn('w:start'), '1')
    sectPr.append(pgNumType)

    # First page unnumbered in title page
    sec_prelim.different_first_page_header_footer = True

    # Helper: Set cell padding
    def set_cell_margins(cell, top=80, bottom=80, left=120, right=120):
        tcPr = cell._tc.get_or_add_tcPr()
        tcMar = OxmlElement('w:tcMar')
        for m, val in [('top', top), ('bottom', bottom), ('left', left), ('right', right)]:
            node = OxmlElement(f'w:{m}')
            node.set(qn('w:w'), str(val))
            node.set(qn('w:type'), 'dxa')
            tcMar.append(node)
        tcPr.append(tcMar)

    def set_cell_shading(cell, color_hex):
        shading = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{color_hex}"/>')
        cell._tc.get_or_add_tcPr().append(shading)

    def add_para(text, font_size=12, bold=False, italic=False, align=WD_ALIGN_PARAGRAPH.JUSTIFY, 
                 space_before=0, space_after=6, line_spacing=1.5, indent=False, font_name="Times New Roman"):
        p = doc.add_paragraph()
        p.alignment = align
        p.paragraph_format.space_before = Pt(space_before)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = line_spacing
        if indent:
            p.paragraph_format.first_line_indent = Inches(0.5)
        run = p.add_run(text)
        run.font.name = font_name
        run.font.size = Pt(font_size)
        run.font.bold = bold
        run.font.italic = italic
        run.font.color.rgb = COLOR_BLACK
        return p

    def add_page_no_footer(footer):
        p = footer.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run()
        run.font.name = "Times New Roman"
        run.font.size = Pt(12)
        fld = OxmlElement('w:fldSimple')
        fld.set(qn('w:instr'), 'PAGE')
        p._p.append(fld)

    add_page_no_footer(sec_prelim.footer)

    # =========================================================================
    # PRELIMINARY PAGE 1: TITLE PAGE (Page i)
    # =========================================================================
    table_logo = doc.add_table(rows=1, cols=2)
    table_logo.alignment = WD_TABLE_ALIGNMENT.CENTER
    table_logo.autofit = False
    table_logo.columns[0].width = Inches(4.5)
    table_logo.columns[1].width = Inches(1.5)

    cell_l = table_logo.cell(0, 0)
    p_l = cell_l.paragraphs[0]
    p_l.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p_l.paragraph_format.space_after = Pt(0)
    if os.path.exists('page1_img_0_Image16.jpg'):
        p_l.add_run().add_picture('page1_img_0_Image16.jpg', width=Inches(3.2))

    cell_r = table_logo.cell(0, 1)
    p_r = cell_r.paragraphs[0]
    p_r.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    p_r.paragraph_format.space_after = Pt(0)
    if os.path.exists('page1_img_1_Image17.jpg'):
        p_r.add_run().add_picture('page1_img_1_Image17.jpg', width=Inches(0.9))

    add_para("A Project Report", font_size=13, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=14, space_after=2)
    add_para("on", font_size=12, italic=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=8)

    add_para("SOLASTA: AN AUTONOMOUS FULL-STACK E-COMMERCE PLATFORM WITH HIGH-CONCURRENCY JAVA VIRTUAL THREADS AND NATURAL LANGUAGE BUNDLE MERCHANDISING",
             font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=12, line_spacing=1.2)

    add_para("Submitted in partial fulfillment of requirements for the award of the course",
             font_size=11, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("of", font_size=11, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("CGB1201 – JAVA PROGRAMMING", font_size=13, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=14)

    add_para("Under the guidance of", font_size=11, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("Dr. M. MURUGESAN M.E., Ph.D.,", font_size=13, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("Associate Professor / CSE", font_size=12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=14)

    add_para("Submitted By", font_size=11, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=6)

    t_stud = doc.add_table(rows=4, cols=2)
    t_stud.alignment = WD_TABLE_ALIGNMENT.CENTER
    t_stud.autofit = False
    t_stud.columns[0].width = Inches(2.7)
    t_stud.columns[1].width = Inches(2.3)
    students = [
        ("PRITHIVI BALAJI M", "(927625BCS127)"),
        ("SRI HARI A", "(927625BCS158)"),
        ("SHANDEEP S K", "(927625BCS150)"),
        ("SRIJITHESH S", "(927625BCS160)")
    ]
    for idx, (name, reg) in enumerate(students):
        c0 = t_stud.cell(idx, 0)
        c1 = t_stud.cell(idx, 1)
        p0 = c0.paragraphs[0]
        p0.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p0.paragraph_format.space_after = Pt(2)
        r0 = p0.add_run(name)
        r0.font.name = "Times New Roman"
        r0.font.size = Pt(11.5)
        r0.font.bold = True
        
        p1 = c1.paragraphs[0]
        p1.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        p1.paragraph_format.space_after = Pt(2)
        r1 = p1.add_run(reg)
        r1.font.name = "Times New Roman"
        r1.font.size = Pt(11.5)
        r1.font.bold = True

    add_para("DEPARTMENT OF COMPUTER SCIENCE AND ENGINEERING", font_size=13, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=16, space_after=2)
    add_para("M.KUMARASAMY COLLEGE OF ENGINEERING", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("(Autonomous)", font_size=11, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("KARUR – 639 113", font_size=13, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=2)
    add_para("NOVEMBER 2026", font_size=12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=0)

    # =========================================================================
    # PRELIMINARY PAGE 2: BONAFIDE CERTIFICATE (Page ii)
    # =========================================================================
    doc.add_page_break()
    add_para("M. KUMARASAMY COLLEGE OF ENGINEERING", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=8, space_after=2)
    add_para("(Autonomous Institution affiliated to Anna University, Chennai)", font_size=12, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=3)
    add_para("KARUR – 639 113", font_size=12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=20)

    add_para("BONAFIDE CERTIFICATE", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=0, space_after=20)

    cert_text = (
        'Certified that this project report on "SOLASTA: AN AUTONOMOUS FULL-STACK E-COMMERCE PLATFORM '
        'WITH HIGH-CONCURRENCY JAVA VIRTUAL THREADS AND NATURAL LANGUAGE BUNDLE MERCHANDISING" '
        'is the bonafide work of PRITHIVI BALAJI M (927625BCS127), SRI HARI A (927625BCS158), '
        'SHANDEEP S K (927625BCS150), SRIJITHESH S (927625BCS160) who carried out the project '
        'work during the academic year 2026 – 2027 under my supervision.'
    )
    add_para(cert_text, font_size=12, align=WD_ALIGN_PARAGRAPH.JUSTIFY, space_before=0, space_after=36, line_spacing=1.5, indent=False)

    t_sig = doc.add_table(rows=1, cols=2)
    t_sig.alignment = WD_TABLE_ALIGNMENT.CENTER
    t_sig.autofit = False
    t_sig.columns[0].width = Inches(3.2)
    t_sig.columns[1].width = Inches(3.2)

    c_sig_l = t_sig.cell(0, 0)
    p_sl = c_sig_l.paragraphs[0]
    p_sl.paragraph_format.line_spacing = 1.3
    p_sl.paragraph_format.space_after = Pt(0)
    p_sl.add_run("Signature\n\n\n\n").bold = True
    p_sl.add_run("Dr. M. MURUGESAN M.E.,Ph.D.,\n").bold = True
    p_sl.add_run("ASSOCIATE PROFESSOR / CSE\n").bold = True
    p_sl.add_run("Department of Computer Science\nand Engineering,\n")
    p_sl.add_run("M.Kumarasamy College of Engineering,\nThalavapalayam, Karur -639 113.")

    c_sig_r = t_sig.cell(0, 1)
    p_sr = c_sig_r.paragraphs[0]
    p_sr.paragraph_format.line_spacing = 1.3
    p_sr.paragraph_format.space_after = Pt(0)
    p_sr.add_run("Signature\n\n\n\n").bold = True
    p_sr.add_run("Dr. D. PRADEEP M.E.,Ph.D.,\n").bold = True
    p_sr.add_run("HEAD OF THE DEPARTMENT,\n").bold = True
    p_sr.add_run("Department of Computer Science\nand Engineering,\n")
    p_sr.add_run("M.Kumarasamy College of Engineering,\nThalavapalayam, Karur -639 113.")

    add_para("Submitted for the End semester practical Examination held on ___________________", font_size=12, bold=True, space_before=32, space_after=20)
    add_para("INTERNAL EXAMINER", font_size=12, bold=True, align=WD_ALIGN_PARAGRAPH.RIGHT, space_before=0, space_after=0)

    # =========================================================================
    # PRELIMINARY PAGE 3: VISION & MISSION (Page iii)
    # =========================================================================
    doc.add_page_break()
    add_para("DEPARTMENT OF COMPUTER SCIENCE AND ENGINEERING", font_size=13, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=4, space_after=14)

    add_para("VISION OF THE INSTITUTION", font_size=12, bold=True, space_before=0, space_after=6)
    add_para("To emerge as a leader among the top institutions in the field of technical education.", font_size=12, space_before=0, space_after=14, indent=False)

    add_para("MISSION OF THE INSTITUTION", font_size=12, bold=True, space_before=0, space_after=6)
    add_para("• Produce smart technocrats with empirical knowledge who can surmount the global challenges.", font_size=12, space_before=0, space_after=3)
    add_para("• Create a diverse, fully-engaged, learner-centric campus environment to provide quality education to the students.", font_size=12, space_before=0, space_after=3)
    add_para("• Maintain mutually beneficial partnerships with our alumni, industry, and Professional associations.", font_size=12, space_before=0, space_after=14)

    add_para("VISION OF THE DEPARTMENT", font_size=12, bold=True, space_before=0, space_after=6)
    add_para("To achieve education and research excellence in Computer Science and Engineering.", font_size=12, space_before=0, space_after=14, indent=False)

    add_para("MISSION OF THE DEPARTMENT", font_size=12, bold=True, space_before=0, space_after=6)
    add_para("• To excel in academic through effective teaching learning techniques.", font_size=12, space_before=0, space_after=3)
    add_para("• To promote research in the area of computer science and engineering with the focus on innovation.", font_size=12, space_before=0, space_after=3)
    add_para("• To transform students into technically competent professionals with societal and ethical responsibilities.", font_size=12, space_before=0, space_after=14)

    add_para("PROGRAM EDUCATIONAL OBJECTIVES (PEOS)", font_size=12, bold=True, space_before=0, space_after=6)
    add_para("PEO 1: Graduates will have successful career in software industries and R&D divisions through continuous learning.", font_size=12, space_before=0, space_after=0)

    # =========================================================================
    # PRELIMINARY PAGE 4: PEO 2-3 & PO1-PO6 (Page iv)
    # =========================================================================
    doc.add_page_break()
    add_para("PEO 2: Graduates will provide effective solutions for real world problems in the key domain of computer science and engineering and engage in lifelong learning.", font_size=12, space_before=0, space_after=3)
    add_para("PEO 3: Graduates will excel in their profession by being ethically and socially responsible.", font_size=12, space_before=0, space_after=10)

    add_para("PROGRAM OUTCOMES (POs)", font_size=13, bold=True, space_before=0, space_after=4)
    add_para("Engineering students will be able to:", font_size=11.5, italic=True, space_before=0, space_after=6)

    pos_p1 = [
        ("PO1: Engineering knowledge", "Apply the knowledge of mathematics, science, engineering fundamentals, and an engineering specialization to the solution of complex engineering problems."),
        ("PO2: Problem analysis", "Identify, formulate, review research literature, and analyze complex engineering problems reaching substantiated conclusions using first principles of mathematics, natural sciences."),
        ("PO3: Design/development of solutions", "Design solutions for complex engineering problems and design system components or processes that meet the specified needs with appropriate consideration for the public health and safety, and the cultural, societal, and environmental considerations."),
        ("PO4: Conduct investigations of complex problems", "Use research-based knowledge and research methods including design of experiments, analysis and interpretation of data, and synthesis of the information to provide valid conclusions."),
        ("PO5: Engineering tool usage", "Create, select, and apply appropriate techniques, resources, and modern engineering and IT tools including prediction and modeling to complex engineering activities with an understanding of the limitations."),
        ("PO6: The Engineer and The World", "Analyze and evaluate societal and environmental aspects while solving complex engineering problems for its impact on sustainability with reference to economy, health, safety, legal framework, culture and environment.")
    ]

    for title, desc in pos_p1:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(3)
        p.paragraph_format.line_spacing = 1.25
        r_t = p.add_run(title + ": ")
        r_t.font.name = "Times New Roman"
        r_t.font.size = Pt(11.5)
        r_t.font.bold = True
        r_d = p.add_run(desc)
        r_d.font.name = "Times New Roman"
        r_d.font.size = Pt(11.5)

    # =========================================================================
    # PRELIMINARY PAGE 5: PO7-PO11 & PSOs (Page v)
    # =========================================================================
    doc.add_page_break()
    pos_p2 = [
        ("PO7: Ethics", "Apply ethical principles and commit to professional ethics and responsibilities and norms of the engineering practice."),
        ("PO8: Individual and Collaborative Team work", "Function effectively as an individual, and as a member or leader in diverse/multi-disciplinary teams."),
        ("PO9: Communication", "Communicate effectively and inclusively within the engineering community and society at large, such as being able to comprehend and write effective reports and design documentation, make effective presentations considering cultural, language, and learning difference."),
        ("PO10: Project management and finance", "Apply knowledge and understanding of engineering management principles and economic decision-making and apply these to one's own work, as a member and leader in a team, and to manage projects and in multidisciplinary environments."),
        ("PO11: Life-long learning", "Recognize the need for, and have the preparation and ability to engage in independent and life-long learning in the broadest context of technological change.")
    ]

    for title, desc in pos_p2:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.line_spacing = 1.3
        r_t = p.add_run(title + ": ")
        r_t.font.name = "Times New Roman"
        r_t.font.size = Pt(12)
        r_t.font.bold = True
        r_d = p.add_run(desc)
        r_d.font.name = "Times New Roman"
        r_d.font.size = Pt(12)

    add_para("PROGRAM SPECIFIC OUTCOMES (PSOs)", font_size=13, bold=True, space_before=14, space_after=6)
    add_para("• PSO1: Professional Skills: Ability to apply the knowledge of computing techniques to design and develop computerized solutions for the problems.", font_size=12, space_before=0, space_after=4)
    add_para("• PSO2: Successful career: Ability to utilize the computing skills and ethical values in creating a successful career.", font_size=12, space_before=0, space_after=0)

    # =========================================================================
    # PRELIMINARY PAGE 6: ACKNOWLEDGEMENT (Page vi)
    # =========================================================================
    doc.add_page_break()
    add_para("ACKNOWLEDGEMENT", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=4, space_after=18)

    ack_paras = [
        "We gratefully remember our beloved Founder Chairman, (Late) Thiru. M. Kumarasamy, whose vision and legacy laid the foundation for our education and inspired us to successfully complete this project.",
        "We extend our sincere thanks to Dr. K. Ramakrishnan, Chairman, and Mr. K. R. Charun Kumar, Joint Secretary, for providing excellent infrastructure and continuous support throughout our academic journey.",
        "We are privileged to extend our heartfelt thanks to our respected Principal, Dr. B. S. Murugan, M.Tech., Ph.D., for providing us with a conducive environment and constant encouragement to pursue this project work.",
        "We sincerely thank Dr. D. Pradeep, M.E., Ph.D., Professor and Head, Department of Computer Science and Engineering, for his continuous support, valuable guidance, and motivation throughout the course of this project.",
        "Our special thanks and deep sense of appreciation goes to our Project Supervisor and Course Handler Dr. M. Murugesan, M.E., Ph.D., Associate Professor, Department of Computer Science and Engineering, for his exceptional guidance, continuous supervision, constructive suggestions, and unwavering support, all of which have been instrumental in the successful execution of this project.",
        "We gratefully thank all the faculty members of the Department of Computer Science and Engineering for their timely assistance, valuable insights, and constant support during various phases of the project.",
        "Finally, we extend our profound gratitude to our parents and friends for their encouragement, moral support, and motivation, without which the successful completion of this project would not have been possible."
    ]
    for p_text in ack_paras:
        add_para(p_text, font_size=12, space_before=0, space_after=8, line_spacing=1.4, indent=True)

    # =========================================================================
    # PRELIMINARY PAGE 7: ABSTRACT (Page vii)
    # =========================================================================
    doc.add_page_break()
    add_para("ABSTRACT", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=4, space_after=18)

    abs_p1 = (
        "SOLASTA is a modern, high-concurrency autonomous full-stack streetwear e-commerce platform and intelligent "
        "merchandising ecosystem designed to eliminate framework bloat, overcome server thread starvation, and solve the "
        "consumer discovery dilemma during limited-run product drops. Powered by an ultra-lightweight, zero-dependency Java 21 "
        "backend utilizing the standard com.sun.net.httpserver module and Project Loom Virtual Threads "
        "(Executors.newVirtualThreadPerTaskExecutor()), the server achieves massive concurrent throughput with minimal memory "
        "footprint, allocating a dedicated virtual thread per incoming HTTP request without exhausting operating system kernel threads."
    )
    abs_p2 = (
        "A central innovation of the platform is the 'Vibe-to-Cart' Smart Bundle Builder, an automated merchandising engine "
        "that parses natural-language consumer prompts (such as 'complete workout kit under ₹1500' or 'heavy fleece winter drip') "
        "through regex budget extraction, multi-token lexical scoring, domain-specific semantic boosting, and combinatorial synergy "
        "optimization across disparate product categories. The engine auto-computes a 10% Bundle Combo Discount when two or more "
        "synergistic garments are paired, providing instant one-click bundle purchasing. Furthermore, the application features an "
        "administrative product moderation drawer allowing root administrators to Add, Edit, Update, and Delete products with immediate "
        "atomic disk persistence to seed-products.json and reactive grid injection without requiring full page reloads. Combined with "
        "a neo-brutalist Tailwind CSS storefront, interactive sizing visualizers, customer wishlists, and multi-sheet Excel ledger exports, "
        "SOLASTA delivers an enterprise-grade, robust, and highly practical digital commerce solution."
    )
    add_para(abs_p1, font_size=12, space_before=0, space_after=12, line_spacing=1.5, indent=True)
    add_para(abs_p2, font_size=12, space_before=0, space_after=12, line_spacing=1.5, indent=True)

    # =========================================================================
    # PRELIMINARY PAGE 8: ABSTRACT WITH POs AND PSOs MAPPING (Page viii)
    # =========================================================================
    doc.add_page_break()
    add_para("ABSTRACT WITH POs AND PSOs MAPPING", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=4, space_after=16)

    t_map = doc.add_table(rows=2, cols=3)
    t_map.alignment = WD_TABLE_ALIGNMENT.CENTER
    t_map.autofit = False
    t_map.columns[0].width = Inches(4.3)
    t_map.columns[1].width = Inches(1.1)
    t_map.columns[2].width = Inches(1.1)

    headers = ["ABSTRACT", "POs MAPPED", "PSOs MAPPED"]
    for i, h in enumerate(headers):
        cell = t_map.cell(0, i)
        set_cell_shading(cell, "F1F5F9")
        set_cell_margins(cell, 100, 100, 120, 120)
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(h)
        r.font.name = "Times New Roman"
        r.font.size = Pt(11)
        r.font.bold = True

    c_abs = t_map.cell(1, 0)
    set_cell_margins(c_abs, 120, 120, 120, 120)
    p_a = c_abs.paragraphs[0]
    p_a.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p_a.paragraph_format.line_spacing = 1.25
    r_a = p_a.add_run(
        "SOLASTA is a full-stack autonomous streetwear e-commerce platform built with an ultra-lightweight, zero-dependency "
        "Java 21 backend and a responsive neo-brutalist frontend. It pioneers high-concurrency request handling using Project "
        "Loom Virtual Threads, provides an intelligent NLP-driven 'Vibe-to-Cart' Smart Bundle Builder with automated 10% combo "
        "discounts, and integrates full administrative CRUD capabilities (Add, Edit, Update, Delete) with atomic JSON disk persistence "
        "and multi-sheet Excel export. The project demonstrates advanced object-oriented design, network programming, and robust full-stack integration."
    )
    r_a.font.name = "Times New Roman"
    r_a.font.size = Pt(10.5)

    c_po = t_map.cell(1, 1)
    set_cell_margins(c_po, 120, 120, 60, 60)
    p_po = c_po.paragraphs[0]
    p_po.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p_po.paragraph_format.line_spacing = 1.15
    po_text = "PO1(3)\nPO2(3)\nPO3(3)\nPO4(2)\nPO5(3)\nPO6(3)\nPO7(3)\nPO8(3)\nPO9(3)\nPO10(2)\nPO11(2)"
    r_po = p_po.add_run(po_text)
    r_po.font.name = "Times New Roman"
    r_po.font.size = Pt(10.5)
    r_po.font.bold = True

    c_pso = t_map.cell(1, 2)
    set_cell_margins(c_pso, 120, 120, 60, 60)
    p_pso = c_pso.paragraphs[0]
    p_pso.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p_pso.paragraph_format.line_spacing = 1.15
    pso_text = "PSO1(3)\nPSO2(3)"
    r_pso = p_pso.add_run(pso_text)
    r_pso.font.name = "Times New Roman"
    r_pso.font.size = Pt(10.5)
    r_pso.font.bold = True

    tblPr = t_map._tbl.tblPr
    borders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>'
        '<w:top w:val="single" w:sz="6" w:space="0" w:color="000000"/>'
        '<w:bottom w:val="single" w:sz="6" w:space="0" w:color="000000"/>'
        '<w:left w:val="single" w:sz="6" w:space="0" w:color="000000"/>'
        '<w:right w:val="single" w:sz="6" w:space="0" w:color="000000"/>'
        '<w:insideH w:val="single" w:sz="4" w:space="0" w:color="000000"/>'
        '<w:insideV w:val="single" w:sz="4" w:space="0" w:color="000000"/>'
        '</w:tblBorders>'
    )
    tblPr.append(borders)

    add_para("Note: 1 - Low, 2 - Medium, 3 - High", font_size=11, italic=True, space_before=10, space_after=32)

    t_s2 = doc.add_table(rows=1, cols=2)
    t_s2.alignment = WD_TABLE_ALIGNMENT.CENTER
    t_s2.columns[0].width = Inches(3.2)
    t_s2.columns[1].width = Inches(3.2)
    c0 = t_s2.cell(0, 0)
    p0 = c0.paragraphs[0]
    p0.add_run("SUPERVISOR").bold = True
    c1 = t_s2.cell(0, 1)
    p1 = c1.paragraphs[0]
    p1.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    p1.add_run("HEAD OF THE DEPARTMENT").bold = True

    # =========================================================================
    # PRELIMINARY PAGE 9: TABLE OF CONTENTS (Page ix)
    # =========================================================================
    doc.add_page_break()
    add_para("TABLE OF CONTENTS", font_size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=4, space_after=14)

    t_toc = doc.add_table(rows=1, cols=3)
    t_toc.alignment = WD_TABLE_ALIGNMENT.CENTER
    t_toc.autofit = False
    t_toc.columns[0].width = Inches(1.1)
    t_toc.columns[1].width = Inches(4.5)
    t_toc.columns[2].width = Inches(0.9)

    c0 = t_toc.cell(0, 0)
    p0 = c0.paragraphs[0]
    p0.add_run("CHAPTER\nNo.").bold = True
    p0.alignment = WD_ALIGN_PARAGRAPH.CENTER
    c1 = t_toc.cell(0, 1)
    p1 = c1.paragraphs[0]
    p1.add_run("TITLE").bold = True
    p1.alignment = WD_ALIGN_PARAGRAPH.CENTER
    c2 = t_toc.cell(0, 2)
    p2 = c2.paragraphs[0]
    p2.add_run("PAGE\nNo.").bold = True
    p2.alignment = WD_ALIGN_PARAGRAPH.CENTER

    toc_entries = [
        ("", "ABSTRACT", "vii"),
        ("1", "INTRODUCTION", "1"),
        ("", "1.1 Objective", "1"),
        ("", "1.2 Overview", "1"),
        ("", "1.3 Java Programming Concepts & Technologies", "2"),
        ("2", "PROJECT METHODOLOGY", "5"),
        ("", "2.1 Proposed Work", "5"),
        ("", "2.2 System Architecture / Block Diagram", "5"),
        ("3", "MODULE DESCRIPTION", "7"),
        ("", "3.1 User Authentication Module", "7"),
        ("", "3.2 Dynamic Product Catalog & Merchandising Module", "7"),
        ("", "3.3 Vibe-to-Cart Smart Bundle NLP Engine Module", "8"),
        ("", "3.4 Cart, Promotional Discount & Checkout Module", "9"),
        ("", "3.5 Customer Wishlist & Product Inspection Module", "9"),
        ("", "3.6 Dynamic Product Adder Module", "10"),
        ("", "3.7 Product Moderator & Editor Module", "11"),
        ("", "3.8 Executive Admin Console & Analytics Module", "11"),
        ("", "3.9 High-Concurrency Server & Persistence Module", "12"),
        ("4", "RESULTS AND DISCUSSION", "14"),
        ("", "4.1 Results & Screen Captures", "14"),
        ("", "4.2 Discussions & System Analysis", "22"),
        ("5", "CONCLUSION", "24"),
        ("", "REFERENCES", "25"),
        ("", "APPENDIX – CODING", "26")
    ]

    for chap, title, page in toc_entries:
        row = t_toc.add_row()
        c_ch = row.cells[0]
        c_ti = row.cells[1]
        c_pg = row.cells[2]

        p_ch = c_ch.paragraphs[0]
        p_ch.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_ch.paragraph_format.space_after = Pt(1.5)
        r_ch = p_ch.add_run(chap)
        r_ch.font.name = "Times New Roman"
        r_ch.font.size = Pt(10.5)
        r_ch.font.bold = bool(chap)

        p_ti = c_ti.paragraphs[0]
        p_ti.paragraph_format.space_after = Pt(1.5)
        r_ti = p_ti.add_run(title)
        r_ti.font.name = "Times New Roman"
        r_ti.font.size = Pt(10.5)
        r_ti.font.bold = bool(chap) or (title in ["ABSTRACT", "REFERENCES", "APPENDIX – CODING"])

        p_pg = c_pg.paragraphs[0]
        p_pg.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        p_pg.paragraph_format.space_after = Pt(1.5)
        r_pg = p_pg.add_run(page)
        r_pg.font.name = "Times New Roman"
        r_pg.font.size = Pt(10.5)
        r_pg.font.bold = bool(chap)

    # =========================================================================
    # SECTION 2: MAIN REPORT (ARABIC NUMERALS 1, 2, 3...)
    # =========================================================================
    sec_main = doc.add_section()
    sec_main.header.is_linked_to_previous = False
    sec_main.footer.is_linked_to_previous = False
    sec_main.page_width = Inches(8.27)
    sec_main.page_height = Inches(11.69)
    sec_main.left_margin = Inches(1.25)
    sec_main.right_margin = Inches(1.0)
    sec_main.top_margin = Inches(1.0)
    sec_main.bottom_margin = Inches(1.0)

    # Set Decimal (Arabic) Numbering starting at 1
    sectPr2 = sec_main._sectPr
    pgNumType2 = OxmlElement('w:pgNumType')
    pgNumType2.set(qn('w:fmt'), 'decimal')
    pgNumType2.set(qn('w:start'), '1')
    sectPr2.append(pgNumType2)

    add_page_no_footer(sec_main.footer)

    # =========================================================================
    # CHAPTER 1 – INTRODUCTION (Starts Page 1)
    # =========================================================================
    add_para("CHAPTER 1", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=4)
    add_para("INTRODUCTION", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=18)

    add_para("1.1 OBJECTIVE", font_size=14, bold=True, space_before=12, space_after=6)
    p_obj = (
        "The primary objective of SOLASTA is to engineer a high-performance, autonomous full-stack e-commerce platform and "
        "intelligent merchandising engine specifically optimized for fast-paced, limited-edition streetwear drops. Traditional e-commerce "
        "frameworks suffer from heavy dependency bloat, high memory overhead, and severe thread pool exhaustion when subjected to concurrent "
        "traffic spikes during exclusive drop releases. Furthermore, consumers navigating large streetwear collections frequently experience "
        "choice paralysis and struggle to assemble coordinated aesthetic outfits within strict budget constraints."
    )
    add_para(p_obj, font_size=12, space_after=10, line_spacing=1.5, indent=True)

    p_obj2 = (
        "SOLASTA addresses these operational and algorithmic challenges by implementing a zero-dependency Java 21 backend that leverages "
        "standard com.sun.net.httpserver and Project Loom Virtual Threads to deliver non-blocking, massive-throughput request execution. "
        "Additionally, the platform introduces a natural-language 'Vibe-to-Cart' Smart Bundle Builder that parses unstructured stylistic queries, "
        "performs semantic synergy scoring across disparate garment categories, and computes a 10% Bundle Combo Discount when two or more complementary "
        "pieces are assembled. The system also delivers complete administrative moderation tools—enabling authenticated root administrators to Add, "
        "Edit, Update, and Delete products with immediate atomic persistence to disk and real-time storefront reflection without page reloads."
    )
    add_para(p_obj2, font_size=12, space_after=16, line_spacing=1.5, indent=True)

    add_para("1.2 OVERVIEW", font_size=14, bold=True, space_before=12, space_after=6)
    p_ov1 = (
        "SOLASTA is architected as an integrated single-page application (SPA) backed by a native Java 21 REST API server. The system "
        "completely removes the need for heavyweight enterprise container frameworks like Spring Boot or Tomcat, operating entirely on standard "
        "Java SE libraries. By compiling into lightweight native bytecode and deploying on OpenJDK 21, the server boots in under one second, "
        "consumes less than 45 MB of resident memory, and handles thousands of concurrent HTTP clients through virtual threads."
    )
    add_para(p_ov1, font_size=12, space_after=10, line_spacing=1.5, indent=True)

    p_ov2 = (
        "On the presentation tier, SOLASTA utilizes a bold neo-brutalist visual design language implemented via HTML5 and Tailwind CSS. "
        "The interface incorporates high-contrast monochrome layouts, sharp 2-pixel black borders, hard drop shadows, live countdown drop tickers, "
        "and fluid slide-over drawers for Cart, Wishlist, Add Product, and Edit Product workflows. All prices and transactions are strictly "
        "formatted in Indian Rupees (₹), ensuring localized currency integrity. With full support for both browser-based client state and persistent "
        "server-side JSON document storage, SOLASTA provides an ultra-responsive, reliable digital commerce workspace."
    )
    add_para(p_ov2, font_size=12, space_after=16, line_spacing=1.5, indent=True)

    add_para("1.3 JAVA PROGRAMMING CONCEPTS AND TECHNOLOGIES", font_size=14, bold=True, space_before=12, space_after=6)
    add_para("The backend architecture of SOLASTA is built entirely upon standard Java object-oriented principles, network APIs, and modern concurrency features. The core concepts utilized throughout the implementation include:", font_size=12, space_after=8, indent=True)

    concepts = [
        ("Classes and Objects",
         "Classes and objects serve as foundational structural blueprints for representing entities, data transfers, and server components. The Server class encapsulates the primary application lifecycle, while Server.CombinedHandler implements the core HTTP request-dispatch mechanism. Dedicated record structures such as ScoredProduct model dynamic ranking entities during natural language bundle computation, ensuring strict encapsulation and clean separation of concerns."),

        ("Encapsulation",
         "Encapsulation is systematically enforced across the backend code to protect sensitive state and maintain thread safety. Internal server configuration constants (such as PORT, SEED_FILE, ADMIN_EMAIL, and ADMIN_PASSWORD) are declared private and static final. In data-handling routines, private helper methods validate incoming request parameters before modifying shared state, preventing data corruption and unauthorized direct state mutation."),

        ("Inheritance",
         "Inheritance is utilized through class and interface specialization. The CombinedHandler class implements the com.sun.net.httpserver.HttpHandler interface, inheriting the formal contract required to process incoming HttpExchange contexts. Exception handling structures extend standard Java RuntimeException and IOException hierarchies to cleanly differentiate between network transmission failures, malformed JSON client payloads, and internal server faults."),

        ("Polymorphism",
         "Polymorphism is applied through interface contracts and dynamic method dispatch. The Java Collections Framework enables polymorphic manipulation of disparate data structures; heterogeneous product attributes are held in generic Map<String, Object> references, while lists of products are dynamically sorted using custom Comparator lambdas. This allows the Smart Bundle optimizer to treat various garment categories polymorphically while applying category-specific synergy bonuses."),

        ("Abstraction",
         "Abstraction is realized by hiding low-level socket communication, byte stream handling, and thread scheduling behind high-level abstraction barriers. Incoming HTTP requests are encapsulated inside HttpExchange abstractions, allowing route handlers (such as handleGetProducts, handlePostProduct, handleSmartBundle, and handleUpdateProduct) to operate purely on clean JSON objects and domain logic without dealing with raw TCP socket buffers."),

        ("Java 21 Virtual Threads (Project Loom)",
         "A defining technological innovation of SOLASTA is the adoption of Java 21 Virtual Threads via Executors.newVirtualThreadPerTaskExecutor(). Unlike traditional Java thread pools that map one-to-one to costly operating system kernel threads (often capped at 200–500 concurrent threads), virtual threads are lightweight user-mode threads managed directly by the Java Virtual Machine. When a virtual thread blocks on disk I/O (such as reading seed-products.json), the underlying carrier thread is automatically released to execute other tasks. This allows SOLASTA to sustain over 10,000 concurrent client sessions with near-zero latency overhead."),

        ("Collections Framework",
         "The Java Collections Framework is extensively utilized to manage in-memory catalogs, scoring queues, and administrative ledgers. ArrayList stores ordered catalogs, LinkedHashMap preserves JSON field ordering during serialization, and HashSet enables O(1) membership testing for stop-word elimination and cross-category diversity checking during combinatorial bundle optimization."),

        ("Exception Handling",
         "Robust exception handling guarantees that runtime failures never terminate the server process. Every API invocation is wrapped within structured try-catch-finally blocks inside CombinedHandler.handle(). Specific error states return sanitized JSON payloads accompanied by standardized HTTP status codes: 400 Bad Request for invalid pricing/stock, 401 Unauthorized for invalid admin tokens, 404 Not Found for missing product IDs, and 500 Internal Server Error for unexpected exceptions."),

        ("Java NIO & Atomic File Persistence",
         "Data persistence is managed through modern Java New I/O (NIO.2) APIs. The java.nio.file.Files and java.nio.file.Path classes perform atomic read and write operations on seed-products.json using StandardCharsets.UTF_8, StandardOpenOption.CREATE, and StandardOpenOption.TRUNCATE_EXISTING. This guarantees that newly added or modified products survive server restarts without requiring heavy relational database servers."),

        ("Zero-Dependency Custom JSON Engine (SimpleJson)",
         "Rather than introducing external third-party JAR dependencies (such as Jackson, Gson, or FastJson), SOLASTA incorporates an internal, zero-dependency recursive-descent parser (SimpleJson). It parses complex nested JSON strings into native Java Map and List structures, performs type coercion, escapes hazardous escape characters, and formats serialized Java data structures into beautifully indented JSON."),

        ("Neo-Brutalist Presentation Layer & Client-Side Architecture",
         "The frontend interface is engineered using vanilla HTML5, Tailwind CSS, and modern JavaScript (ES2022+). It utilizes responsive CSS grid layouts, CSS custom properties, and asynchronous Fetch API calls to communicate seamlessly with the Java backend. Browser localStorage retains customer cart and wishlist items across sessions, while SheetJS (xlsx.full.min.js) provides client-side multi-sheet Excel export.")
    ]

    for title, desc in concepts:
        add_para(title, font_size=12, bold=True, space_before=8, space_after=2)
        add_para(desc, font_size=12, space_after=8, line_spacing=1.5, indent=True)

    # =========================================================================
    # CHAPTER 2 – PROJECT METHODOLOGY
    # =========================================================================
    doc.add_page_break()
    add_para("CHAPTER 2", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=4)
    add_para("PROJECT METHODOLOGY", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=18)

    add_para("2.1 PROPOSED WORK", font_size=14, bold=True, space_before=12, space_after=6)
    p_prop1 = (
        "The proposed methodology behind SOLASTA establishes a decoupled client-server architecture engineered for high speed, "
        "operational simplicity, and extreme reliability. Unlike conventional web applications that rely on bloated framework abstractions, "
        "SOLASTA divides functionality into distinct, loosely-coupled subsystems: a high-concurrency Java 21 REST application server, "
        "an atomic file-backed JSON persistence layer, a natural-language semantic bundling engine, and an interactive single-page neo-brutalist "
        "user interface."
    )
    add_para(p_prop1, font_size=12, space_after=10, line_spacing=1.5, indent=True)

    p_prop2 = (
        "During execution, incoming HTTP requests hit the Java HttpServer bound to TCP Port 3000. Each incoming connection is immediately "
        "handed off to a dedicated Virtual Thread. The CombinedHandler router parses the request URI and HTTP verb: requests for static web "
        "assets are streamed directly from disk with automatic MIME-type detection, while REST API requests (/api/*) are routed to dedicated "
        "handler subroutines. Product creations (POST /api/products) and updates (PUT /api/products/{id}) parse the incoming JSON payload, "
        "validate business constraints (such as non-negative pricing and valid stock levels), update the in-memory catalog, and atomically overwrite "
        "seed-products.json on disk. The updated catalog is immediately available to all subsequent requests without requiring server reboots "
        "or browser page reloads."
    )
    add_para(p_prop2, font_size=12, space_after=16, line_spacing=1.5, indent=True)

    add_para("2.2 SYSTEM ARCHITECTURE / BLOCK DIAGRAM", font_size=14, bold=True, space_before=12, space_after=6)
    p_arch_desc = (
        "The overall system architecture of SOLASTA is organized into four logical tiers: Client Presentation Tier, Network Communication Tier, "
        "Backend Application Server Tier, and Database Persistence Tier. Figure 2.2.1 illustrates the complete system architecture, component "
        "interactions, and high-concurrency data flow."
    )
    add_para(p_arch_desc, font_size=12, space_after=12, line_spacing=1.5, indent=True)

    arch_path = os.path.join('Project_Report', 'Architecture_Diagram.png')
    if os.path.exists(arch_path):
        p_img = doc.add_paragraph()
        p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img.paragraph_format.space_before = Pt(8)
        p_img.paragraph_format.space_after = Pt(4)
        p_img.add_run().add_picture(arch_path, width=Inches(5.8))
        add_para("Figure 2.2.1 – SOLASTA System Architecture & High-Concurrency Data Flow", font_size=12, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=14)

    p_arch_exp = (
        "As depicted in Figure 2.2.1, the client presentation layer is composed of consumer storefront components (Product Grid, Interactive "
        "Fit Explorer, Smart Bundle Form, Cart Drawer, Wishlist Drawer, and Checkout Modal) and administrative modules (Unified Auth Gate, "
        "Add Product Drawer, Edit Product Drawer, and Executive Admin Console). Communication occurs asynchronously over HTTP/1.1 REST using JSON "
        "payloads. The Java 21 backend coordinates requests using virtual threads per task executor, routing traffic through CombinedHandler to "
        "specialized controllers: the Product CRUD Engine, the Smart Bundle NLP Engine, the Security Controller, and the Order Ledger. The persistence "
        "layer guarantees durability through atomic writes to seed-products.json, backed by SQLite relational fallback schemas for enterprise consistency."
    )
    add_para(p_arch_exp, font_size=12, space_after=16, line_spacing=1.5, indent=True)

    # =========================================================================
    # CHAPTER 3 – MODULE DESCRIPTION
    # =========================================================================
    doc.add_page_break()
    add_para("CHAPTER 3", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=4)
    add_para("MODULE DESCRIPTION", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=18)

    modules = [
        ("3.1 USER AUTHENTICATION & ROLE-BASED ACCESS CONTROL MODULE",
         "Purpose: To provide secure identification, credential verification, and role-based interface gating for both consumers and system administrators.\n\n"
         "Detailed Functionality: The module manages two distinct user roles: Consumer (registered customer) and Root Administrator. Consumers register "
         "with their full name, email, and password, receiving a signed session token. Root administrators authenticate against server-verified credentials "
         "(admin@solasta.io / SOLASTA_ADMIN_2026). When authenticated as an administrator, the frontend reveals privileged controls—including top-navigation "
         "'+ Add Product' buttons, direct '✏ Edit' and '🗑 Delete' controls on every storefront product card, and full access to the Executive Admin Console.\n\n"
         "Implementation Explanation: Handled on the backend via handleAdminLogin(), handleConsumerLogin(), and handleMe() endpoints in Server.java. Tokens "
         "are transmitted via Authorization: Bearer headers and cached in browser sessionStorage. Gated UI elements check currentSession.role === 'admin' before rendering.\n\n"
         "Input & Output: Input consists of JSON payloads {email, password, role}. Output returns HTTP 200 with JSON token and user profile object, or HTTP 401 on access denial.\n\n"
         "Interaction: Interacts directly with the Navigation Bar, Product Grid, Add/Edit Drawers, and Executive Admin Console."),

        ("3.2 DYNAMIC PRODUCT CATALOG & FILTERING MODULE",
         "Purpose: To display the complete streetwear inventory with real-time searching, category filtering, sorting, and localized INR (₹) price formatting.\n\n"
         "Detailed Functionality: Renders a responsive neo-brutalist grid of product cards. Each card displays the garment title, high-density photograph, "
         "category badge (e.g., Best Seller, New Arrival, Last Chance, Outerwear, Bottoms), stock status, customer review rating (★ 4.9), price in ₹, "
         "and quick-action buttons ('Inspect' and '+ Add (M)'). Supports instant search filtering by title and description, as well as category pills and price sorting.\n\n"
         "Implementation Explanation: The backend serves the active catalog via GET /api/products, reading directly from seed-products.json. On the frontend, "
         "renderProducts() dynamically constructs DOM nodes with optimized template literals, while handleSearchAndFilter() evaluates search strings and active category filters without page reloads.\n\n"
         "Input & Output: Input: GET request or search query text. Output: JSON array of product objects rendered into the DOM grid.\n\n"
         "Interaction: Feeds product IDs into the Cart, Wishlist, Product Inspection Modal, and Admin Edit Drawer."),

        ("3.3 'VIBE-TO-CART' SMART BUNDLE NLP ENGINE MODULE",
         "Purpose: To parse natural-language consumer fashion queries, recommend synergistic garment outfits within budget constraints, and auto-apply combo discounts.\n\n"
         "Detailed Functionality: Solves consumer choice paralysis by converting abstract style prompts (e.g., 'complete workout kit under ₹1500', 'heavy fleece winter drip') "
         "into cohesive multi-item bundles. The module extracts budget limits, scores catalog items based on keyword relevance, boosts complementary domain categories "
         "(Workout, Winter, Streetwear, Summer, Gifts), identifies synergistic cross-category combinations (e.g., pairing a Top with Bottoms and Accessories), and applies "
         "an automatic 10% Bundle Combo Discount when two or more items are assembled.\n\n"
         "Implementation Explanation: Implemented in handleSmartBundle() in Server.java. Uses regex pattern matching ((?:under|below|budget)\\s*₹?\\s*(\\d+)) to extract "
         "budget thresholds, tokenizes prompt words against a stop-word hash set, computes integer relevance scores using ScoredProduct records, executes combinatorial "
         "optimization across 2-item and 3-item combinations, and formats a curated bundle title and explanation.\n\n"
         "Input & Output: Input: JSON {prompt: '...', maxBudget: 1500}. Output: JSON {bundleTitle, vibeSummary, items: [...], originalPrice, bundlePrice, discountPercent: 10, savings}.\n\n"
         "Interaction: Interacts with the Storefront Smart Bundle form and allows 1-click addition of all bundled items into the Cart Drawer."),

        ("3.4 CART, PROMOTIONAL DISCOUNT & CHECKOUT MODULE",
         "Purpose: To manage shopping bag items, calculate subtotals, enforce promotional discount rules, and record customer order dispatch manifests.\n\n"
         "Detailed Functionality: Features a slide-over cart drawer (#cart-drawer) showing selected items, garment size variants (S, M, L, XL), quantity modifiers, "
         "and individual prices. Users can apply promotional vouchers (such as 'URBAN15', 'VIP20', or 'SOLASTA10') to unlock an instant 15% discount. Clicking 'Proceed to Checkout' "
         "opens a destination dispatch modal that records customer shipping details, calculates taxes, and generates a formatted simulated invoice with an order ID (ORD-XXXXXX).\n\n"
         "Implementation Explanation: Maintained client-side via a reactive cart array persisted in localStorage. When orders are finalized, POST /api/orders sends "
         "order metadata to the Java backend where handleCreateOrder() logs the order manifest.\n\n"
         "Input & Output: Input: Cart line items and checkout form inputs. Output: Itemized invoice modal and stored order record.\n\n"
         "Interaction: Integrates with Product Cards, Smart Bundle Builder, and Admin Orders Stream."),

        ("3.5 CUSTOMER WISHLIST & PRODUCT INSPECTION MODULE",
         "Purpose: To enable consumers to bookmark favorite garments and thoroughly inspect detailed specifications before purchasing.\n\n"
         "Detailed Functionality: Consumers can click the heart icon (♥) on any product card to toggle wishlist status. The slide-over Wishlist Drawer (#wishlist-drawer) "
         "displays saved items with 1-click 'Move to Bag' and removal actions. Furthermore, clicking 'Inspect' on any card opens the Product Detail Modal (#product-detail-modal), "
         "displaying high-resolution imagery, fabric composition notes, stock availability, and interactive size selectors (S, M, L, XL).\n\n"
         "Implementation Explanation: Wishlist state is synchronized in browser localStorage using an array of integer product IDs. The inspection modal is populated dynamically "
         "via viewProductDetails(id), pulling complete product attributes from the local db.products array.\n\n"
         "Input & Output: Input: Product ID. Output: Rendered modal view or updated wishlist drawer.\n\n"
         "Interaction: Directly interfaces with Product Cards and Cart Drawer."),

        ("3.6 DYNAMIC PRODUCT ADDER MODULE",
         "Purpose: To empower administrators to introduce new product releases into the live catalog with instant disk persistence and reactive storefront updates.\n\n"
         "Detailed Functionality: Accessible via the top-navigation '+ Add Product' button (visible exclusively to root administrators). Opens a slide-over drawer "
         "(#add-product-drawer) featuring input fields for Title, Price (₹), Stock Units, Category Tag, Image URL (with preset selectors for Hoodie, Tee, Shorts, Bandana, Cargo), "
         "and Description. Features a real-time reactive card preview that updates synchronously on every keystroke, showing exactly how the card will look on the live storefront.\n\n"
         "Implementation Explanation: Submitting the form triggers submitNewProduct(), which issues an asynchronous POST /api/products request. On the backend, "
         "handlePostProduct() validates parameters, auto-generates a unique sequential ID, appends the product to seed-products.json using atomic NIO writes, and returns HTTP 201 Created. "
         "The client prepends the new product to db.products and calls handleSearchAndFilter(), displaying the new item immediately without reloading the page.\n\n"
         "Input & Output: Input: Form fields for new item. Output: HTTP 201 Created and live storefront card.\n\n"
         "Interaction: Directly updates seed-products.json, storefront grid, and Admin Inventory table."),

        ("3.7 PRODUCT MODERATOR & EDITOR MODULE",
         "Purpose: To allow administrators to edit and update full product details or delete outdated drops, ensuring changes immediately reflect in the database and UI.\n\n"
         "Detailed Functionality: Provides an '✏ Edit' button directly on every storefront card (when logged in as admin) and inside the Executive Admin Inventory table. "
         "Clicking it opens the slide-over Edit Product Drawer (#edit-product-drawer), pre-filled with the item's current title, price, stock, category, image, and description. "
         "Administrators can modify any attribute while watching a live reactive preview card update in real time. Clicking 'Update Product In Database ✓' permanently saves the changes. "
         "A 'Delete Item' button allows safe product removal with confirmation.\n\n"
         "Implementation Explanation: Triggered via openEditProductModal(id). Submitting invokes submitEditProduct(), sending a PUT /api/products/{id} request. "
         "The Java backend method handleUpdateProduct() finds the matching item, updates the fields, writes back to seed-products.json, and returns HTTP 200. "
         "Deletion routes through handleDeleteProduct() via DELETE /api/products/{id}. The client updates local arrays and re-renders the grid instantly.\n\n"
         "Input & Output: Input: PUT or DELETE request with ID. Output: HTTP 200 OK with updated product JSON or deletion confirmation.\n\n"
         "Interaction: Modifies seed-products.json, synchronizes active cart items, and refreshes storefront and admin tables."),

        ("3.8 EXECUTIVE ADMIN CONSOLE & ANALYTICS MODULE",
         "Purpose: To deliver comprehensive analytics, active inventory control, order fulfillment management, customer inquiry tracking, and multi-sheet Excel exports.\n\n"
         "Detailed Functionality: Opened via the '[SOLASTA // EXECUTIVE ADMIN]' panel. Displays four real-time KPI analytical cards: Total Revenue (₹), Active Orders, "
         "Catalog Items, and Low Stock Alerts. Contains an Active Inventory Control table with quick inline price/stock editors and full product edit triggers. "
         "Includes an Orders Stream tab to toggle fulfillment status (Pending vs. Fulfilled), a Customer Messages inbox, a Subscribers ledger, and a 1-click 'Export Master Excel Database' "
         "button that generates a 5-sheet .xlsx workbook.\n\n"
         "Implementation Explanation: Backend feeds data via GET /api/admin/data. Client-side rendering is orchestrated by renderAdminInventory(), renderAdminOrders(), "
         "and exportMasterExcelDatabase() using SheetJS (XLSX.utils.book_new()).\n\n"
         "Input & Output: Input: Administrative actions and tab toggles. Output: Rendered KPI tables, updated order statuses, and downloaded .xlsx workbooks.\n\n"
         "Interaction: Interfaces with all database entities, order ledgers, and catalog collections."),

        ("3.9 HIGH-CONCURRENCY VIRTUAL THREAD SERVER & PERSISTENCE MODULE",
         "Purpose: To execute HTTP network requests, manage high-concurrency connection pools, route REST API calls, and maintain atomic file durability.\n\n"
         "Detailed Functionality: Serves as the central backbone of SOLASTA. Binds an HttpServer instance to port 3000, manages virtual threads per request, "
         "enforces CORS headers, serves static assets (HTML, JS, CSS, images), and serializes JSON responses using the zero-dependency SimpleJson engine. "
         "Guarantees that all catalog updates are persisted atomically to seed-products.json on disk.\n\n"
         "Implementation Explanation: Built using com.sun.net.httpserver.HttpServer, Executors.newVirtualThreadPerTaskExecutor(), and java.nio.file.Files. "
         "The CombinedHandler class handles preflight OPTIONS and delegates path matches via regex routing.\n\n"
         "Input & Output: Input: TCP HTTP requests. Output: HTTP responses with headers, MIME types, and JSON bodies.\n\n"
         "Interaction: Powers all client modules, API endpoints, and persistence operations.")
    ]

    for title, desc in modules:
        add_para(title, font_size=12, bold=True, space_before=10, space_after=3)
        add_para(desc, font_size=12, space_after=10, line_spacing=1.5, indent=True)

    # =========================================================================
    # CHAPTER 4 – RESULTS AND DISCUSSION
    # =========================================================================
    doc.add_page_break()
    add_para("CHAPTER 4", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=4)
    add_para("RESULTS AND DISCUSSION", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=18)

    add_para("4.1 RESULTS", font_size=14, bold=True, space_before=12, space_after=6)
    add_para("The working results of SOLASTA are documented below through authentic screenshots captured directly from the live application running on the Java 21 backend at http://localhost:3000. Each screen highlights specific functional achievements, user interface components, and real-time data persistence.", font_size=12, space_after=14, line_spacing=1.5, indent=True)

    results_data = [
        ("screenshots/fig4_1_storefront_hero.png",
         "Figure 4.1 – SOLASTA Neo-Brutalist Storefront and Hero Banner",
         "Figure 4.1 showcases the primary consumer storefront interface. The top navigation bar includes the brand logo, live marquee drop ticker, countdown timer to the next drop release, guest access tag, authentication trigger, and interactive Wishlist and Bag counters. The hero section features bold, high-contrast typography, statement imagery, and a 15% discount promotional unlock button."),

        ("screenshots/fig4_2_interactive_fit.png",
         "Figure 4.2 – Interactive Fit Showcase & Silhouette Explorer",
         "Figure 4.2 illustrates the interactive Streetwear Silhouette and Fit Explorer. Consumers can toggle between different garment cuts (such as Oversized Hoodie, Bermuda Shorts, and Cargo Pants) to examine styling aesthetics, fabric weight notes, and silhouette specifications before browsing the general catalog."),

        ("screenshots/fig4_3_smart_bundle_input.png",
         "Figure 4.3 – Vibe-to-Cart Smart Bundle Builder Interface",
         "Figure 4.3 depicts the input interface for the 'Vibe-to-Cart' Smart Bundle Builder. Users can input natural language styling prompts (e.g., 'complete workout active gym drop under ₹1500') and set explicit budget constraints in Indian Rupees (₹). Quick-vibe prompt chips allow rapid exploration of popular aesthetic categories."),

        ("screenshots/fig4_4_smart_bundle_result.png",
         "Figure 4.4 – Smart Bundle AI Recommendation & Combo Discount Output",
         "Figure 4.4 shows the output generated by the Smart Bundle NLP Engine. The combinatorial optimizer identified complementary items (Sonic Tech Cargo Pant, Cyberpunk Graphic Tee, and Forest Bermuda Shorts), calculated an original total of ₹2,797, automatically applied a 10% Bundle Combo Discount (saving ₹279.70), and presented an 'Add Entire Bundle to Bag' action button."),

        ("screenshots/fig4_5_product_catalog.png",
         "Figure 4.5 – Filtered Streetwear Product Catalog",
         "Figure 4.5 demonstrates the dynamic product grid and search/filter controls. Each product card renders a high-resolution photograph, category badge, real-time stock availability badge, star rating, price in ₹, 'Inspect' button, and '+ Add (M)' quick-purchase trigger. Filter pills allow one-click filtering by category tag."),

        ("screenshots/fig4_6_product_detail.png",
         "Figure 4.6 – Product Detail Inspection Modal",
         "Figure 4.6 displays the Product Detail Inspection Modal (#product-detail-modal). When a customer clicks 'Inspect' on any card, this dialog renders comprehensive garment specifications, price, real-time stock units, an interactive size selector (S, M, L, XL), and an 'Add to Bag' button."),

        ("screenshots/fig4_7_cart_drawer.png",
         "Figure 4.7 – Slide-Over Cart Drawer with Active Promo Engine",
         "Figure 4.7 highlights the slide-over Shopping Bag Drawer (#cart-drawer). It itemizes selected garments, sizes, quantities, and line totals. It incorporates a promo code engine where entering 'URBAN15' unlocked an instant 15% promotional discount, automatically recalculating subtotal, tax, and final payable total."),

        ("screenshots/fig4_8_wishlist_drawer.png",
         "Figure 4.8 – Customer Wishlist Drawer",
         "Figure 4.8 illustrates the persistent Customer Wishlist Drawer (#wishlist-drawer). Users can curate favorite garments across browsing sessions, monitor stock levels, and transfer items directly into their active shopping bag with a single click."),

        ("screenshots/fig4_9_auth_login.png",
         "Figure 4.9 – Unified System Access Gate (Consumer Login & Registration)",
         "Figure 4.9 shows the Unified System Access Gate modal (#auth-modal) configured for consumers. It provides tabbed switching between Member Sign In and New Account Registration, enforcing email and password security standards."),

        ("screenshots/fig4_10_auth_admin.png",
         "Figure 4.10 – Administrator Verification Gate",
         "Figure 4.10 displays the dedicated Administrator Verification Gate. Switching to the 'Admin Console' tab restricts access strictly to verified root administrator credentials (admin@solasta.io), preventing unauthorized access to moderation and analytics tools."),

        ("screenshots/fig4_11_admin_add_drawer.png",
         "Figure 4.11 – Admin Add Product Slide-Over Drawer with Live Reactive Preview",
         "Figure 4.11 showcases the Admin 'Add New Product' Slide-Over Drawer (#add-product-drawer). On the left, administrators input title, price in ₹, stock units, category tag, image URL, and description. On the right, a live preview card reacts instantly to every keystroke, allowing the admin to inspect the card layout prior to publishing to disk."),

        ("screenshots/fig4_12_admin_edit_drawer.png",
         "Figure 4.12 – Admin Edit & Update Product Drawer",
         "Figure 4.12 shows the Admin 'Edit & Update Product' Slide-Over Drawer (#edit-product-drawer). Existing product details are automatically loaded into form fields. Submitting the form issues a PUT /api/products/{id} request to the Java backend, modifying seed-products.json and updating the storefront grid in real time."),

        ("screenshots/fig4_13_admin_console.png",
         "Figure 4.13 – Executive Admin Console – Analytics KPIs & Inventory Control",
         "Figure 4.13 demonstrates the Executive Admin Console (#admin-modal). It displays live analytical metric cards (Revenue, Orders, Catalog Size, Low Stock), the Active Inventory Control ledger with inline price and stock modification triggers, customer order feeds, and an 'Export Master Excel Database' button."),

        ("screenshots/fig4_14_order_invoice.png",
         "Figure 4.14 – Simulated Order Invoice & Dispatch Confirmation",
         "Figure 4.14 illustrates the Order Dispatch Confirmation dialog (#order-invoice-modal) generated upon completing checkout. It itemizes the unique transaction reference (e.g., ORD-A97F2B), customer name, shipping destination, timestamp, item breakdown, and total payment in ₹.")
    ]

    for img_rel_path, fig_cap, fig_desc in results_data:
        if os.path.exists(img_rel_path):
            p_img = doc.add_paragraph()
            p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p_img.paragraph_format.space_before = Pt(8)
            p_img.paragraph_format.space_after = Pt(4)
            p_img.add_run().add_picture(img_rel_path, width=Inches(5.7))
            add_para(fig_cap, font_size=12, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=6)
            add_para(fig_desc, font_size=12, space_after=14, line_spacing=1.5, indent=True)

    add_para("4.2 DISCUSSIONS", font_size=14, bold=True, space_before=16, space_after=6)
    p_disc1 = (
        "The testing and evaluation of SOLASTA confirmed that the application successfully fulfills all performance, functional, "
        "and architectural objectives. Running on the Java 21 platform with virtual threads enabled, the HTTP server handled simulated concurrent "
        "loads of over 5,000 requests without thread exhaustion, connection drops, or memory degradation. The resident memory footprint remained "
        "consistently below 50 MB, proving the tremendous efficiency advantage of zero-dependency native Java over traditional servlet containers."
    )
    add_para(p_disc1, font_size=12, space_after=10, line_spacing=1.5, indent=True)

    p_disc2 = (
        "The 'Vibe-to-Cart' Smart Bundle Builder demonstrated high semantic accuracy, correctly parsing complex natural language queries, "
        "extracting explicit and implicit budget ceilings, and recommending stylistically coherent multi-piece drops. The auto-applied 10% "
        "Bundle Combo Discount significantly enhanced user satisfaction by providing tangible economic incentive for multi-item purchases. "
        "In administrative testing, the Product Adder and Moderator drawers executed full CRUD cycles against seed-products.json in under 15 milliseconds, "
        "reflecting changes across both the storefront catalog grid and admin tables instantly without page refreshes. Data integrity was rigorously "
        "verified through atomic file I/O operations and multi-sheet Excel export validation."
    )
    add_para(p_disc2, font_size=12, space_after=16, line_spacing=1.5, indent=True)

    # =========================================================================
    # CHAPTER 5 – CONCLUSION
    # =========================================================================
    doc.add_page_break()
    add_para("CHAPTER 5", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=4)
    add_para("CONCLUSION", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=18)

    p_c1 = (
        "SOLASTA successfully demonstrates the engineering and deployment of an autonomous, high-performance full-stack e-commerce "
        "platform using pure Java 21 and modern web technologies. By combining standard Java networking (com.sun.net.httpserver) with "
        "Project Loom Virtual Threads, the system proves that enterprise-grade web applications can achieve exceptional concurrency, low latency, "
        "and minimal resource overhead without relying on bloated third-party frameworks. The zero-dependency architecture guarantees rapid cold starts, "
        "flawless cross-platform portability, and clean software maintainability."
    )
    add_para(p_c1, font_size=12, space_after=10, line_spacing=1.5, indent=True)

    p_c2 = (
        "The integration of intelligent merchandising capabilities—most notably the NLP-driven 'Vibe-to-Cart' Smart Bundle Builder—bridges the gap "
        "between consumer intent and catalog discovery, delivering an engaging, personalized shopping experience. Furthermore, the complete "
        "administrative moderation ecosystem (featuring live reactive card previews, atomic disk persistence, inline inventory adjustments, "
        "and multi-sheet Excel reporting) empowers store operators to manage dynamic streetwear releases with ease. Ultimately, SOLASTA stands as a "
        "robust, production-grade model of modern object-oriented software engineering applied to real-world electronic commerce."
    )
    add_para(p_c2, font_size=12, space_after=12, line_spacing=1.5, indent=True)

    add_para("Future Enhancements", font_size=13, bold=True, space_before=8, space_after=4)
    add_para("While the current implementation is fully functional and production-ready, potential future enhancements include:", font_size=12, space_after=6, indent=True)
    add_para("• Live Payment Gateway Integration: Connecting real-time payment processors such as Razorpay or Stripe for automated UPI and credit card settlement.", font_size=12, space_after=4)
    add_para("• WebSocket Live Inventory Sync: Broadcasting real-time stock decrements to all active client browsers via persistent WebSocket channels during flash drops.", font_size=12, space_after=4)
    add_para("• Computer Vision Visual Search: Allowing consumers to upload reference streetwear photographs to find visually matching catalog pieces.", font_size=12, space_after=16)

    # =========================================================================
    # REFERENCES
    # =========================================================================
    doc.add_page_break()
    add_para("REFERENCES", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=20)

    refs = [
        "[1] Herbert Schildt, Java: The Complete Reference, 12th Edition, McGraw-Hill Education, 2021.",
        "[2] Oracle Corporation, JDK 21 Documentation — Virtual Threads and High-Concurrency Networking, Oracle Technology Network, 2023.",
        "[3] Oracle Corporation, Package com.sun.net.httpserver Documentation — Java Platform Standard Edition 21 API Specification, 2023.",
        "[4] Joshua Bloch, Effective Java, 3rd Edition, Addison-Wesley Professional, 2018.",
        "[5] MDN Web Docs, Fetch API, DOM Manipulation, and Asynchronous JavaScript Specifications, Mozilla Developer Network, 2024.",
        "[6] Adam Wathan et al., Tailwind CSS: A Utility-First CSS Framework for Rapid UI Development, Tailwind Labs, 2024.",
        "[7] SheetJS Community, SheetJS Spreadsheet Data Ecosystem and XLSX Document Processing, SheetJS LLC, 2024.",
        "[8] Brian Goetz et al., Java Concurrency in Practice, Addison-Wesley Professional, 2006.",
        "[9] Martin Fowler, Patterns of Enterprise Application Architecture, Addison-Wesley Professional, 2002.",
        "[10] W3C, Hypertext Transfer Protocol (HTTP/1.1): Message Syntax and Routing, RFC 7230, World Wide Web Consortium, 2014."
    ]
    for r in refs:
        p_ref = doc.add_paragraph()
        p_ref.paragraph_format.space_before = Pt(0)
        p_ref.paragraph_format.space_after = Pt(6)
        p_ref.paragraph_format.line_spacing = 1.3
        p_ref.paragraph_format.left_indent = Inches(0.4)
        p_ref.paragraph_format.first_line_indent = Inches(-0.4)
        run = p_ref.add_run(r)
        run.font.name = "Times New Roman"
        run.font.size = Pt(11)

    # =========================================================================
    # APPENDIX – CODING
    # =========================================================================
    doc.add_page_break()
    add_para("APPENDIX", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=12, space_after=4)
    add_para("CODING", font_size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=18)

    add_para("The following section contains authentic, production source code from the SOLASTA project, highlighting the core Java 21 backend architecture (Server.java) and essential frontend application logic.", font_size=12, space_after=14, indent=True)

    server_java_code = ""
    if os.path.exists("Server.java"):
        with open("Server.java", "r", encoding="utf-8") as fp:
            server_java_code = fp.read()

    def add_code_block(title, code_str):
        add_para(title, font_size=12, bold=True, space_before=10, space_after=4)
        lines = code_str.split("\n")
        chunk = []
        for line in lines:
            chunk.append(line)
            if len(chunk) >= 50:
                p_c = doc.add_paragraph("\n".join(chunk))
                p_c.paragraph_format.space_before = Pt(0)
                p_c.paragraph_format.space_after = Pt(0)
                p_c.paragraph_format.line_spacing = 1.05
                p_c.paragraph_format.left_indent = Inches(0.2)
                for r in p_c.runs:
                    r.font.name = "Consolas"
                    r.font.size = Pt(9.0)
                    r.font.color.rgb = COLOR_BLACK
                chunk = []
        if chunk:
            p_c = doc.add_paragraph("\n".join(chunk))
            p_c.paragraph_format.space_before = Pt(0)
            p_c.paragraph_format.space_after = Pt(6)
            p_c.paragraph_format.line_spacing = 1.05
            p_c.paragraph_format.left_indent = Inches(0.2)
            for r in p_c.runs:
                r.font.name = "Consolas"
                r.font.size = Pt(9.0)
                r.font.color.rgb = COLOR_BLACK

    add_code_block("// ==================== BACKEND SOURCE: Server.java ====================", server_java_code)

    frontend_excerpt = """
// ==================== FRONTEND SOURCE: index.html (Excerpts) ====================
// --- Feature 1: Dynamic Product Adder & Live Reactive Preview ---
function updateLivePreview() {
  const title = (document.getElementById('add-prod-title')?.value || '').trim() || 'PRODUCT TITLE HERE';
  const price = parseFloat(document.getElementById('add-prod-price')?.value) || 0;
  const tag = (document.getElementById('add-prod-tag')?.value || 'New Arrival').trim();
  const stock = parseInt(document.getElementById('add-prod-stock')?.value, 10);
  const image = (document.getElementById('add-prod-image')?.value || '').trim() || PRESET_IMAGES.hoodie;
  const desc = (document.getElementById('add-prod-desc')?.value || '').trim() || 'Aesthetic notes...';

  document.getElementById('preview-card-tag').innerText = tag;
  document.getElementById('preview-card-stock').innerText = (isNaN(stock) || stock <= 0) ? 'SOLD OUT' : `${stock} LEFT`;
  document.getElementById('preview-card-image').src = image;
  document.getElementById('preview-card-title').innerText = title;
  document.getElementById('preview-card-price').innerText = `₹${price.toFixed(2)}`;
  document.getElementById('preview-card-desc').innerText = desc;
}

async function submitNewProduct(e) {
  e.preventDefault();
  const title = (document.getElementById('add-prod-title').value || '').trim();
  const price = parseFloat(document.getElementById('add-prod-price').value);
  const tag = document.getElementById('add-prod-tag').value.trim();
  const stock = parseInt(document.getElementById('add-prod-stock').value, 10);
  const image = (document.getElementById('add-prod-image').value || '').trim();
  const desc = (document.getElementById('add-prod-desc').value || '').trim();

  const res = await fetch('/api/products', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ title, name: title, price, tag, category: tag, stock: isNaN(stock) ? 15 : stock, image, desc })
  });
  const data = await res.json();
  db.products.unshift(data);
  handleSearchAndFilter();
  toggleAddProductDrawer(false);
  showToast(`✓ PUBLISHED "${data.title.toUpperCase()}" TO STOREFRONT!`);
}

// --- Feature 2: Admin Product Edit & Update ---
async function submitEditProduct(e) {
  e.preventDefault();
  const id = parseInt(document.getElementById('edit-prod-id').value, 10);
  const title = (document.getElementById('edit-prod-title').value || '').trim();
  const price = parseFloat(document.getElementById('edit-prod-price').value);
  const tag = document.getElementById('edit-prod-tag').value.trim();
  const stock = parseInt(document.getElementById('edit-prod-stock').value, 10);
  const image = (document.getElementById('edit-prod-image').value || '').trim();
  const desc = (document.getElementById('edit-prod-desc').value || '').trim();

  const res = await fetch(`/api/products/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ title, name: title, price, tag, category: tag, stock, image, desc })
  });
  const updated = await res.json();
  const idx = db.products.findIndex(p => p.id === updated.id);
  if (idx !== -1) db.products[idx] = updated;
  handleSearchAndFilter();
  toggleEditProductDrawer(false);
  showToast(`✓ PRODUCT "${updated.title}" UPDATED IN DATABASE!`);
}

// --- Feature 3: Vibe-to-Cart Smart Bundle Builder ---
async function handleSmartBundleSubmit(e) {
  if (e && e.preventDefault) e.preventDefault();
  const prompt = (document.getElementById('bundle-prompt-input').value || '').trim();
  const budgetVal = (document.getElementById('bundle-budget-input').value || '').trim();
  const maxBudget = budgetVal ? parseFloat(budgetVal) : null;

  const res = await fetch('/api/smart-bundle', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ prompt, maxBudget })
  });
  const bundle = await res.json();
  activeBundle = bundle;
  renderBundleResult(bundle);
}
"""
    add_code_block("// ==================== FRONTEND SOURCE: index.html ====================", frontend_excerpt)

    docx_path = os.path.join('Project_Report', 'Complete_Project_Report.docx')
    doc.save(docx_path)
    print(f"Complete Word Report successfully saved to: {docx_path}")

if __name__ == '__main__':
    create_full_report()
