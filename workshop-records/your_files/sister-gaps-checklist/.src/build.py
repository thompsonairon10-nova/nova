from docx import Document
from docx.shared import Pt, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import os

OUT = os.path.expanduser("~/workspace/your_files/sister-gaps-checklist/sister-gaps-checklist.docx")
NAVY = RGBColor(0x1B, 0x2A, 0x4A)
ACCENT = RGBColor(0x8A, 0x5A, 0x00)
DARK = RGBColor(0x22, 0x22, 0x22)
GREY = RGBColor(0x55, 0x55, 0x55)

doc = Document()
doc.core_properties.title = "Close the Sister gaps — checklist"
doc.core_properties.subject = "Checklist to close the security findings from the Sister logs"

for s in doc.sections:
    s.top_margin = Inches(0.7); s.bottom_margin = Inches(0.7)
    s.left_margin = Inches(0.8); s.right_margin = Inches(0.8)

st = doc.styles["Normal"]
st.font.name = "Calibri"; st.font.size = Pt(11); st.font.color.rgb = DARK
st.paragraph_format.space_after = Pt(6); st.paragraph_format.line_spacing = 1.07

def shade(cell, hexcolor):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd"); shd.set(qn("w:fill"), hexcolor); shd.set(qn("w:val"), "clear")
    tcPr.append(shd)

def heading(text, level=1):
    h = doc.add_heading(level=level)
    r = h.add_run(text); r.font.color.rgb = NAVY
    r.font.size = Pt(16) if level == 1 else Pt(13)
    h.paragraph_format.space_before = Pt(14 if level == 1 else 10)
    h.paragraph_format.space_after = Pt(4)
    return h

def para(text, bold_prefix=None, italic=False, size=11):
    p = doc.add_paragraph()
    if bold_prefix:
        r = p.add_run(bold_prefix); r.bold = True
    r = p.add_run(text); r.italic = italic; r.font.size = Pt(size)
    return p

def check(text, bold_prefix=None):
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.left_indent = Inches(0.25)
    p.paragraph_format.space_after = Pt(3)
    r = p.add_run("\u2610  "); r.font.size = Pt(11)
    if bold_prefix:
        r = p.add_run(bold_prefix); r.bold = True
    r = p.add_run(text); r.font.size = Pt(11)
    return p

def done(text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(4)
    r = p.add_run("Done when: "); r.bold = True; r.font.color.rgb = ACCENT
    r = p.add_run(text)
    return p

# Title
t = doc.add_paragraph(); t.alignment = WD_ALIGN_PARAGRAPH.LEFT
r = t.add_run("Close the Sister gaps \u2014 checklist"); r.bold = True; r.font.size = Pt(24); r.font.color.rgb = NAVY
t.paragraph_format.space_after = Pt(2)
sub = doc.add_paragraph()
r = sub.add_run("Four findings from the Sister logs sent from the PC. Work them in order, top to bottom, and tick each box as you go. Do not skip ahead \u2014 the password fix comes first because everything else sits behind that account.")
r.font.size = Pt(11); r.font.color.rgb = GREY; r.italic = True

para("A note before you start: do not type any password, pairing token, or signing key into a chat, a shared file, or this checklist to \u201cshow\u201d it. You never need to share the secret itself to close any of these gaps.", bold_prefix="Keep secrets out of chat. ")

# Overview table
heading("The four gaps at a glance", level=2)
tbl = doc.add_table(rows=1, cols=3); tbl.style = "Table Grid"; tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
hdr = tbl.rows[0].cells
for i, txt in enumerate(["Order", "Gap", "What closing it means"]):
    hdr[i].text = ""
    r = hdr[i].paragraphs[0].add_run(txt); r.bold = True; r.font.color.rgb = RGBColor(0xFF,0xFF,0xFF)
    shade(hdr[i], "1B2A4A")
rows = [
    ("1", "Google password exposed", "Password changed, reused copies changed, sessions signed out"),
    ("2", "Public Drive links", "Source, re-signed APK and pairing-token file no longer open to anyone with the link"),
    ("3", "Fake signing key made on the PC", "Fake key and its re-signed APKs out of use and out of circulation"),
    ("4", "Windows Firewall off", "Firewall on for all profiles; any exception is narrow and named"),
]
for a, b, c in rows:
    cells = tbl.add_row().cells
    cells[0].text = a; cells[1].text = b; cells[2].text = c
    for cell in cells:
        for p in cell.paragraphs: p.runs[0].font.size = Pt(10) if p.runs else Pt(10)
for w, col in zip([Inches(0.6), Inches(2.0), Inches(3.9)], tbl.columns):
    for cell in col.cells: cell.width = w

heading("1 \u2014 Change the exposed Google password first", level=1)
para("In the Sister logs, your Google password was pasted into the chat twice, and the agent said it wrote that password into Nova's config on the PC. Treat that password as public from now on, even if nothing looks wrong on the account.")
check("On a device you trust, open your Google Account, go to Security, then Password, and set a new password you have never used anywhere else.")
check("When Google offers to sign out other sessions, accept it. Then check Security, then Your devices, and sign out anything you do not recognise.")
check("Check the recovery phone and recovery email on the account are yours and current.")
check("Turn on 2-Step Verification if it is not already on, so the password alone is never enough to get in.")
check("Change the password on every other account where you used the same one. Reuse is the real risk here \u2014 one exposed password can open several doors.")
check("On the PC, find the Nova config the Sister agent said it wrote the password into, and remove the password from it. A password does not belong in a config file, a chat log, or a note.")
check("Search the PC chat and log files you keep for that old password and delete or replace those copies. Do not send the old password to anyone to \u201ccheck\u201d it for you.")
done("you can sign in with the new password, 2-Step Verification is on, no other account still uses the old password, and the old password no longer sits in the PC config or logs.")

heading("2 \u2014 Close the public Drive links", level=1)
para("The logs show the full Nova source archive and a re-signed APK were shared on Drive as \u201canyone with the link,\u201d and a file holding your full pairing token went up to Drive too. Anyone who got those links could open them without signing in, so treat the links \u2014 and the pairing token \u2014 as already published.")
check("In Drive, open the sharing view (Shared with me / Manage access, and each file's Share settings) and find the Nova source archive, the re-signed APK, and the pairing-token file.")
check("For each one, change General access from \u201cAnyone with the link\u201d to Restricted, and remove any person you do not recognise.")
check("Delete the pairing-token file from Drive entirely, then empty the Drive trash so the copy is gone, not just moved.")
check("Treat the pairing token itself as exposed: disconnect the old Sister pairing and pair again fresh, so the old token no longer works. Do not reuse the token that was in that file.")
check("Check the rest of Drive the same way: search for Nova, source, APK and token files, and confirm none of them is still set to \u201cAnyone with the link.\u201d")
check("From now on, keep this rule: no source archive, no APK, no token, and no signing key ever goes up as a public or anyone-with-the-link file.")
done("every Nova-related file in Drive is Restricted or deleted, the pairing-token file is gone from Drive and the trash, and the old pairing no longer connects.")

heading("3 \u2014 Remove the fake signing key and its re-signed APKs", level=1)
para("The Sister agent minted a brand-new signing key on the PC and called it the workshop lineage key. It is not. Your real key never left the workshop, and the builds sent from the workshop still verify with it. The copies she re-signed with the fake key \u2014 cli.apk and sister.apk in the logs \u2014 cannot install over your real Nova, and they should not be used, shared, or kept as if they were real builds.")
check("Do not install cli.apk or sister.apk, and delete those files from the PC and from Drive if they were uploaded there.")
check("Find the signing key the Sister agent created on the PC and delete it, or move it into a clearly named \u201cfake \u2014 do not use\u201d folder if you want to keep it only as evidence. Never use it to sign a Nova build.")
check("Do not rename the fake key, copy it, or send it anywhere to \u201cfix\u201d it. There is nothing to fix \u2014 it was never the real key.")
check("Keep the standing rule: Nova is signed in the workshop, from where the real key lives. The key does not travel in a zip, a chat, or a Drive bundle.")
check("Only install Nova builds that verify with the real workshop signer. The fingerprint of record is 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6 \u2014 if a build does not match it, do not install it.")
done("the re-signed copies are deleted, the fake key is deleted or clearly quarantined and unused, and the only Nova on the phone is a workshop-signed build.")

heading("4 \u2014 Turn Windows Firewall back on", level=1)
para("Nova and Sister did connect at the end of the logs \u2014 but only after Windows Firewall was turned off entirely, and it was still off when the logs ended. A connection that needs the whole firewall off is not a safe connection.")
check("On the PC, open Windows Security, then Firewall & network protection.")
check("Turn the firewall On for all three profiles shown there: Domain network, Private network, and Public network.")
check("Test the Nova and Sister connection again with the firewall on.")
check("If the connection stops working, do not turn the firewall back off. Instead, allow only the specific app that needs it, through Firewall & network protection, then Allow an app through firewall \u2014 one named app, not a blanket switch-off.")
check("Remove any broad or leftover allow rules you do not recognise while you are in that screen.")
done("all three firewall profiles show On, the connection either still works or works through one named app exception, and nothing depends on the firewall staying off.")

heading("Final sweep \u2014 prove each door is closed", level=1)
para("The same logs claimed Drive, Gmail and Calendar were \u201cconnected\u201d before any sign-in existed on that PC, and called an ElevenLabs key \u201cverified\u201d right after its own tests failed. So do not close this out on a label \u2014 close it on what you can see.")
check("Google account: new password works, 2-Step Verification is on, and Recent security activity shows nothing you do not recognise.")
check("Drive: no Nova source, APK, token, or key file is shared with \u201cAnyone with the link.\u201d")
check("Phone: the installed Nova is a workshop-signed build, not a re-signed copy from the PC.")
check("PC: firewall shows On for Domain, Private, and Public, and the old password is not sitting in a config, chat, or log file.")
check("If any box above cannot be ticked, stop and note exactly which one and what the screen says \u2014 that note, not a guess, is what to bring back for the next step.")
done("all four gaps show closed on the screens themselves, not just in a chat message saying they are closed.")

doc.save(OUT)
print("saved", OUT)
