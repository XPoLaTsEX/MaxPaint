# Play listing notes - Max Paint

## Store listing (English)
- App name: Max Paint
- Short description (80): Big-button drawing for toddlers: paint, stickers, colouring pages. No ads.
- Full description:
  Max Paint is a simple drawing app made for toddlers.
  - Big colour and tool buttons, no text menus.
  - Pencil, brush, marker, spray, fill bucket, eraser and stamped shapes.
  - Animal stickers, animal colouring pages, and a family picture with mom, dad, house and garden.
  - Every drawing is saved in the app's gallery.
  - Parent corner with PIN: sound on/off, app pinning, clear, star or delete drawings.
  - No ads, no in-app purchases, no internet, no data collected.

## Store listing (Ελληνικά)
- Όνομα: Max Paint
- Σύντομη περιγραφή: Ζωγραφική με μεγάλα κουμπιά για νήπια: χρώματα, αυτοκόλλητα, ζωγραφιές. Χωρίς διαφημίσεις.
- Πλήρης περιγραφή:
  Το Max Paint είναι απλή εφαρμογή ζωγραφικής για νήπια.
  - Μεγάλα κουμπιά χρωμάτων και εργαλείων, χωρίς μενού με κείμενο.
  - Μολύβι, πινέλο, μαρκαδόρος, σπρέι, κουβάς, γόμα και σχήματα.
  - Αυτοκόλλητα ζώων, ζώα για χρωμάτισμα και οικογενειακή ζωγραφιά με μαμά, μπαμπά, σπίτι και κήπο.
  - Κάθε ζωγραφιά αποθηκεύεται στη συλλογή της εφαρμογής.
  - Γωνία γονέα με PIN: ήχος, καρφίτσωμα εφαρμογής, καθάρισμα, αστέρι ή διαγραφή ζωγραφιών.
  - Χωρίς διαφημίσεις, αγορές, διαδίκτυο και συλλογή δεδομένων.

## Assets needed
- App icon 512x512 PNG (from the user's artwork).
- Feature graphic 1024x500 PNG/JPG.
- Tablet screenshots: at least 4 (7-inch and 10-inch), portrait and landscape. `adb shell screencap` works.
- Category: Art & Design. Tags: drawing, kids.
- Contact email (required on Play). Privacy policy URL (GitHub Pages).

## Release
- Upload key: create once, keep outside the repo, back it up. Enrol in Play App Signing.
- Build: `./release.sh` -> app/build/outputs/bundle/release/max-paint-signed.aab
- Each upload: raise versionCode in app/build.gradle.
