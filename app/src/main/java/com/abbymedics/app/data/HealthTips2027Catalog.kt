package com.abbymedics.app.data

internal object HealthTips2027Catalog {
    private const val REVIEW_DATE_2027 = "2026-12-23"
    const val TIP_COUNT_2027 = 366

    private data class TipContent(val title: String, val summary: String)
    private data class TipTopic(
        val category: String,
        val sourceName: String,
        val sourceUrl: String,
        val entries: List<TipContent>
    )

    private fun topic(
        category: String,
        sourceName: String,
        sourceUrl: String,
        entriesText: String
    ): TipTopic {
        val entries = entriesText.trimIndent().lines().filter { it.isNotBlank() }.map { row ->
            val columns = row.split('|', limit = 2)
            require(columns.size == 2) { "Invalid 2027 health tip entry: $row" }
            TipContent(columns[0].trim(), columns[1].trim())
        }
        return TipTopic(category, sourceName, sourceUrl, entries)
    }

    private val tipTopics = listOf(
        // 1. Blood pressure & heart health (27)
        topic(
            category = "Blood pressure & heart health",
            sourceName = "WHO: Hypertension",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/hypertension",
            entriesText = """
                Know your blood pressure numbers|High blood pressure often has no warning signs, so regular checks are the reliable way to detect it.
                Rest before measuring blood pressure|Sit quietly for 5 minutes before taking a blood pressure reading for a more consistent result.
                Sit with your back supported|Keep both feet flat on the floor and your back supported when checking your blood pressure.
                Place the cuff at heart level|Rest your arm on a flat surface so the blood pressure cuff aligns roughly with the middle of your chest.
                Use a properly sized cuff|A cuff that is too small or too large can lead to an inaccurate reading; ask a clinician to confirm your fit.
                Keep a home blood pressure log|Writing down dates, times, and readings helps your clinician see patterns rather than a single snapshot.
                Ease up on added salt gradually|Cutting back on salty sauces, seasoning cubes, and processed foods helps lower daily sodium intake.
                Taste food before salting it|Sampling meals before reaching for the salt shaker makes it easier to use less sodium.
                Use herbs and spices for flavour|Ginger, garlic, lemon, and fresh herbs add flavour without raising salt intake.
                Check food labels for sodium|Comparing sodium amounts on packaged foods helps you pick lower-salt options.
                Rinse canned foods when practical|Draining and rinsing canned beans or vegetables can remove some excess sodium.
                Avoid stopping blood pressure tablets early|Continue prescribed medicines even when you feel well unless your clinician advises a change.
                Take blood pressure medicine at the same time|Linking your dose to a daily habit helps keep blood pressure steadier across the day.
                Include potassium-rich whole foods|Fruits, vegetables, and legumes support heart health unless your clinician gave you a potassium limit.
                Aim for steady brisk walking|Regular aerobic activity helps strengthen the heart and supports healthy blood pressure.
                Limit saturated and trans fats|Choosing grilled, steamed, or boiled meals over deep-fried foods supports heart health.
                Add legumes and fish to weekly meals|Beans, lentils, and fish offer heart-friendly protein options compared with fatty meats.
                Manage stress alongside heart care|Chronic stress can raise blood pressure habits; simple breathing pauses help you reset.
                Keep alcohol within safe limits|Cutting back on alcohol can meaningfully lower high blood pressure over time.
                Ask how caffeine affects your readings|Avoid coffee or energy drinks shortly before measuring your blood pressure.
                Get screened during routine visits|Even adults who feel healthy benefit from periodic blood pressure screening.
                Notice warning signs of very high pressure|Severe headache, chest pain, shortness of breath, or vision changes need urgent medical care.
                Track weight trends steadily|Gradual weight management helps reduce strain on the heart and blood vessels.
                Bring your home monitor to clinic once|A clinician can compare your home cuff against a clinic reading to confirm accuracy.
                Empty your bladder before a reading|A full bladder can temporarily push a blood pressure measurement higher.
                Share family heart history with your doctor|Knowing about early heart disease or stroke helps tailor your screening schedule.
                Celebrate steady daily heart habits|Small consistent choices in salt, movement, and medication add up across the whole year.
            """
        ),
        // 2. Blood sugar & diabetes care (27)
        topic(
            category = "Blood sugar & diabetes care",
            sourceName = "WHO: Diabetes",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/diabetes",
            entriesText = """
                Know common high blood sugar symptoms|Frequent urination, unusual thirst, fatigue, or blurred vision warrant a clinical check.
                Get routine blood sugar screening if at risk|Family history, age, or higher body weight make periodic glucose testing worthwhile.
                Build balanced meals with fibre|Pairing whole grains, vegetables, and protein helps slow rapid blood sugar swings.
                Swap sugary drinks for plain water|Sweetened sodas and juices raise blood sugar quickly without lasting fullness.
                Watch portion sizes of refined carbs|Smaller servings of white rice, white bread, or pastries help smooth post-meal energy.
                Choose whole grains over refined flour|Whole oats, brown rice, millet, or whole-wheat foods digest more steadily.
                Walk for 10 minutes after meals|Light post-meal walking helps muscles use glucose more efficiently.
                Keep meal timing fairly consistent|Regular meals make it easier to manage hunger and prescribed diabetes medicines.
                Never skip meals without a plan if on insulin|Some diabetes medicines can cause low blood sugar if meals are delayed; follow your care plan.
                Recognise low blood sugar warning signs|Shakiness, sweating, dizziness, or confusion can signal low glucose and require prompt action.
                Carry a fast-acting sugar option if advised|If you use medicines that can lower glucose sharply, keep a clinician-approved option handy.
                Check your feet every single day|If you live with diabetes, look for cuts, blisters, redness, or swelling daily.
                Wear comfortable, protective footwear|Closed, well-fitting shoes help protect sensitive feet from unnoticed injuries.
                Keep skin between toes clean and dry|Moist skin folds can invite fungal infections; dry toes gently after bathing.
                Keep annual eye checks on your calendar|Diabetes can affect the eyes quietly, so routine retinal checks help protect vision.
                Ask about routine kidney checks|Simple urine and blood tests help detect early kidney strain linked to high blood sugar.
                Log blood sugar readings with context|Noting whether a reading was fasting or after a meal helps your clinician adjust care.
                Store insulin and test strips properly|Follow the package temperature guidance and avoid leaving supplies in direct sun or heat.
                Rotate injection sites as instructed|If you use insulin, changing sites helps keep skin healthy and absorption reliable.
                Tell clinicians about foot numbness|Tingling or reduced feeling in the feet deserves early assessment and care advice.
                Choose unsweetened snacks like nuts or fruit|Whole snacks satisfy hunger better than sweets and biscuits.
                Ask a dietitian about local food swaps|Traditional staples can fit healthy eating plans with smart portions and vegetables.
                Protect sick days with a written plan|Illness can raise blood sugar unexpectedly; ask your clinician what to do when unwell.
                Keep blood pressure and cholesterol in view|Heart protection is a core part of long-term diabetes self-management.
                Check expiry dates on glucose test strips|Expired strips can produce unreliable readings and mislead daily decisions.
                Avoid smoking to protect small blood vessels|Tobacco increases the risk of eye, kidney, and foot complications with diabetes.
                Bring your glucose log to every review|Sharing trends helps your care team refine your daily routine safely.
            """
        ),
        // 3. Kidney health (26)
        topic(
            category = "Kidney health",
            sourceName = "National Kidney Foundation: Kidney Health",
            sourceUrl = "https://www.kidney.org/kidney-topics/kidney-health",
            entriesText = """
                Respect your body's thirst signals|Steady hydration helps kidneys filter waste, unless you have a prescribed fluid restriction.
                Be cautious with frequent painkiller use|Using NSAID painkillers too often or in high doses can strain the kidneys; ask a pharmacist first.
                Control blood pressure to protect kidneys|High blood pressure is one of the leading causes of gradual kidney damage.
                Manage blood sugar for long-term kidney care|High glucose levels over time can injure the tiny filtering units inside the kidneys.
                Ask about a urine albumin test if at risk|Early kidney changes often show up in urine tests before any symptoms appear.
                Check kidney function before herbal remedies|Some unlicensed herbal mixtures can harm the kidneys; consult a clinician before using them.
                Ease back on ultra-processed foods|Highly processed meals often carry extra sodium and phosphorus additives.
                Keep sodium intake modest daily|Lower salt helps manage both blood pressure and fluid balance for kidney health.
                Stay active most days of the week|Regular movement helps manage weight, blood pressure, and blood sugar together.
                Notice persistent swelling in ankles or face|Unexplained puffiness around the eyes, hands, or ankles deserves a medical check.
                Report foamy or darkened urine|Visible changes in urine colour, odour, or foam can be useful clues for a clinician.
                Avoid taking leftover antibiotics|Antibiotics should match the infection and kidney function; follow a current prescription.
                Tell every clinician if you have kidney disease|Some medicine doses must be adjusted when kidney function is reduced.
                Drink clean, safe drinking water|Safe water reduces infection risk and supports daily hydration comfortably.
                Do not ignore painful or burning urination|Prompt treatment of urinary infections helps prevent spread upward toward the kidneys.
                Empty your bladder when you feel the urge|Holding urine regularly can increase discomfort and urinary infection risk.
                Maintain a healthy body weight steadily|Avoiding extreme crash diets helps keep metabolism and kidneys balanced.
                Skip excessive sugary energy drinks|High sugar and stimulant drinks are tough on hydration and overall metabolic health.
                Avoid tobacco products entirely|Smoking narrows blood vessels and reduces healthy blood flow to the kidneys.
                Ask before starting high-dose protein powders|Very high protein supplements are not suited for everyone; check if you have kidney risk.
                Keep regular follow-ups if you have risk factors|People with diabetes, hypertension, or family kidney disease benefit from scheduled checks.
                Watch for unexplained nausea or fatigue|Persistent tiredness, poor appetite, or nausea can have many causes and warrant review.
                Limit high-sodium instant noodles and crisps|Occasional treats are fine, but daily salty snacks add up quickly.
                Stay aware of heat dehydration risks|Replacing fluids during hot workdays helps prevent acute kidney stress.
                Keep a complete list of kidney-affecting meds|Bringing all prescriptions and over-the-counter items helps pharmacists double-check safety.
                Ask what your eGFR number means|Understanding your basic lab result empowers you to track kidney wellness over time.
            """
        ),
        // 4. Malaria & mosquito prevention (26)
        topic(
            category = "Malaria & mosquito prevention",
            sourceName = "WHO: Malaria",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/malaria",
            entriesText = """
                Sleep under a treated mosquito net nightly|An insecticide-treated net is one of the most reliable protections against night-biting mosquitoes.
                Tuck your mosquito net firmly around the mattress|Gaps around the base let mosquitoes slip in while you sleep.
                Inspect mosquito nets regularly for holes|Mend small tears right away so the barrier stays effective all season.
                Hang the net early before dusk|Setting the net down before evening helps keep mosquitoes out before bedtime.
                Clear standing water around your home|Old tyres, buckets, gutters, and flowerpots collect rainwater where mosquitoes breed.
                Cover water storage drums tightly|Sealed lids prevent mosquitoes from laying eggs in household water containers.
                Drain puddles or clogged yard channels|Removing stagnant water after heavy rain lowers nearby mosquito numbers.
                Wear long sleeves and trousers at dusk|Covering exposed skin reduces bites during peak evening mosquito hours.
                Use approved insect repellent when outdoors|Follow the product label carefully, especially when applying for children.
                Fit window and door screens where possible|Mesh screens help keep flying insects outdoors while allowing fresh air inside.
                Keep doors closed around sunset|Limiting open doorways at dusk stops mosquitoes from moving into bedrooms.
                Seek testing early for fever in malaria areas|A rapid diagnostic test or blood slide confirms malaria before starting treatment.
                Do not assume every fever is malaria|Testing ensures you get the right treatment for the actual cause of illness.
                Finish your full prescribed malaria course|Stopping treatment early when feeling better lets the infection return and promotes resistance.
                Watch for severe malaria warning signs|Confusion, repeated vomiting, trouble breathing, or extreme weakness need urgent hospital care.
                Ask about preventive care during pregnancy|Prenatal clinics in malaria-endemic regions offer specific protection for mother and baby.
                Protect young children with nets every night|Children under five face higher risks from severe malaria and benefit from consistent netting.
                Keep spare mosquito net clips handy|Easy repairs make it simpler to keep nets hanging properly every night.
                Ask your clinic about malaria vaccines for kids|In eligible areas, recommended childhood malaria vaccines add extra protection.
                Take travel prevention advice before trips|When visiting higher-risk regions, ask a clinician early about preventive steps.
                Use fans if available indoors|Gentle airflow can make it slightly harder for mosquitoes to land and bite.
                Wash treated nets according to guidance|Avoid harsh scrubbing or drying treated nets in direct blazing sun for long periods.
                Replace worn-out nets during local campaigns|Nets gradually lose effectiveness over years of regular use and washing.
                Keep bed spaces clear of damp laundry|Hanging clothes over the net can pull it open or leave damp spots against the mesh.
                Record when a fever began|Telling the clinician when symptoms started helps guide evaluation and follow-up.
                Return for care if fever does not settle|Persistent symptoms after starting treatment always deserve prompt reassessment.
            """
        ),
        // 5. Digestive & gut health (26)
        topic(
            category = "Digestive & gut health",
            sourceName = "MedlinePlus: Digestive Diseases",
            sourceUrl = "https://medlineplus.gov/digestivediseases.html",
            entriesText = """
                Chew your food slowly and thoroughly|Breaking food down well makes digestion smoother and helps you notice fullness sooner.
                Include vegetables and beans for daily fibre|Fibre supports regular bowel movements and nourishes helpful gut bacteria.
                Increase fibre gradually alongside water|Jumping up too fast without enough fluids can cause temporary bloating or gas.
                Stay hydrated to help prevent constipation|Fluids keep stools softer and easier to pass comfortably.
                Keep regular meal and toilet routines|Giving your body unhurried time after meals supports comfortable regularity.
                Avoid lying down right after heavy meals|Waiting 2 to 3 hours before bed helps reduce acid reflux and heartburn.
                Notice personal heartburn trigger foods|Very spicy, greasy, or late-night meals trigger discomfort for some people.
                Try smaller, more frequent meals if bloated|Lighter portions put less pressure on the stomach during busy days.
                Limit heavy fried foods in the evening|Fatty dinners digest slowly and can disrupt comfortable sleep.
                Enjoy fermented foods if they suit you|Plain yoghurt or traditional fermented foods can be a gentle part of a balanced diet.
                Pause and relax before eating|Rushing meals under stress can lead to swallowing excess air and indigestion.
                Wash raw fruits and vegetables cleanly|Clean produce helps prevent stomach upsets and foodborne infections.
                Avoid drinking untreated water when travelling|Safe, boiled, or sealed water helps prevent sudden diarrhoeal illness.
                Replace fluids during mild stomach bugs|Oral rehydration solution helps replenish water and salts lost from diarrhoea or vomiting.
                Take prescribed antibiotics only when needed|Unnecessary antibiotics can upset helpful gut bacteria and cause loose stools.
                Move your body daily to support digestion|Gentle walking stimulates natural gut movement and eases sluggishness.
                Watch for persistent heartburn or swallowing pain|Frequent acid symptoms deserve clinical review rather than endless self-treatment.
                Seek prompt care for blood in stool|Any bleeding, black tarry stools, or unexplained weight loss needs timely evaluation.
                Do not rely on daily laxatives without advice|Frequent laxative use should be reviewed by a pharmacist or clinician.
                Keep a simple symptom diary if uneasy|Jotting down meals and symptoms helps spot patterns before a clinic appointment.
                Limit carbonated drinks if prone to gas|Fizzy beverages release extra gas that can worsen abdominal bloating.
                Check if medicines should be taken with food|Some tablets irritate an empty stomach, while others need an empty stomach to work best.
                Avoid smoking to protect stomach lining|Tobacco weakens the valve that keeps stomach acid from rising upward.
                Seek help for severe or sudden belly pain|Intense pain, high fever, or persistent vomiting requires urgent medical attention.
                Ease back into light foods after stomach upset|Plain, easy-to-digest meals help your stomach settle as appetite returns.
                Mention chronic constipation at check-ups|A clinician can look for simple diet, fluid, or medicine causes behind ongoing trouble.
            """
        ),
        // 6. Respiratory & lung health (26)
        topic(
            category = "Respiratory & lung health",
            sourceName = "WHO: Chronic Obstructive Pulmonary Disease",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/chronic-obstructive-pulmonary-disease-(copd)",
            entriesText = """
                Avoid breathing smoke indoors|Indoor cooking smoke and tobacco fumes irritate airways and harm long-term lung health.
                Ventilate kitchens while cooking|Open windows or use cleaner-burning stoves whenever practical to clear smoke quickly.
                Step away from burning rubbish smoke|Outdoor waste smoke carries fine particles that trigger coughing and wheezing.
                Protect yourself from dusty workspaces|Using an appropriate mask or damp-sweeping reduces dust you inhale each day.
                Practise slow belly breathing|Gentle deep breaths through the nose help relax chest tension during busy moments.
                Pay attention to a cough lasting over 2 weeks|A persistent cough deserves medical evaluation to rule out infection or chronic airway issues.
                Check inhaler technique with a pharmacist|Correct spacing and breath timing help asthma or COPD medicines reach the lungs.
                Keep rescue inhalers accessible as prescribed|If you have a prescribed reliever inhaler, check its dose counter and expiry regularly.
                Avoid strong chemical sprays in closed rooms|Cleaning fumes and aerosols can irritate sensitive airways; open a window first.
                Stay active to maintain lung endurance|Regular brisk walking helps breathing muscles work more efficiently over time.
                Recognise wheezing or chest tightness early|Worsening shortness of breath at rest needs prompt clinical attention.
                Protect indoor air from damp mould|Fixing leaks and airing out damp rooms helps reduce mould-related breathing irritation.
                Check air quality before heavy outdoor exercise|On very smoky or dusty days, choose lighter activity or a cleaner indoor space.
                Never smoke inside shared living spaces|Secondhand smoke harms children, elders, and anyone living under the same roof.
                Drink fluids to keep airway mucus thinner|Adequate hydration makes it easier to clear mild congestion comfortably.
                Keep bedding clean to reduce dust mites|Washing sheets regularly in warm water supports easier nighttime breathing.
                Ask about breathing exercises if recovering|Simple guided breathing can rebuild confidence after a chest infection.
                Report coughing up blood immediately|That symptom should always be evaluated urgently by a healthcare professional.
                Notice if shortness of breath disrupts sleep|Waking up gasping or needing extra pillows warrants a check-up for heart or lung health.
                Follow your written asthma action plan|Knowing which steps to take during a flare keeps everyday control calmer and safer.
                Keep pets out of sleeping areas if allergic|Simple bedroom boundaries reduce overnight allergy triggers for sensitive lungs.
                Warm up gently before vigorous exercise|Gradual pacing helps prevent sudden airway irritation in cool or dry air.
                Ask about respiratory vaccines if eligible|Vaccines against flu or pneumonia help prevent serious lung complications.
                Avoid mixing harsh bleach cleaners together|Combining cleaning chemicals creates dangerous fumes that can injure the lungs.
                Take note of work dust or chemical exposure|Mention occupational exposures to your clinician during breathing assessments.
                Give lungs smoke-free recovery days every day|Cleaner air benefits your breathing energy at every age.
            """
        ),
        // 7. Bone, joint & back care (26)
        topic(
            category = "Bone, joint & back care",
            sourceName = "WHO: Musculoskeletal Conditions",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/musculoskeletal-conditions",
            entriesText = """
                Lift heavy items with your knees bent|Keep loads close to your body and avoid twisting your back while lifting.
                Change sitting posture every 30 minutes|Brief shifts and standing resets ease stiffness in the neck and lower back.
                Keep shoulders relaxed while working|Notice if stress pulls your shoulders upward and let them drop gently down.
                Include simple leg-strengthening moves|Strong thigh and hip muscles support and protect the knee joints during daily walking.
                Support your lower back when seated long|A small cushion or folded towel can preserve a comfortable natural curve.
                Choose shoes with supportive soles|Well-cushioned, stable shoes reduce impact on knees, hips, and heels.
                Warm up briefly before heavy chores or sport|A few minutes of gentle movement prepares stiff joints for heavier work.
                Stretch tight hips and hamstrings gently|Slow, pain-free stretches help maintain comfortable mobility through the day.
                Include calcium-rich foods in your diet|Dairy, small whole fish, dark leafy greens, and fortified foods support strong bones.
                Get safe, brief sunlight exposure for vitamin D|Vitamin D helps your body absorb calcium; ask a clinician if you need testing or supplements.
                Carry heavy bags evenly across both shoulders|Alternating sides or using a backpack prevents one-sided neck and shoulder strain.
                Hold phones closer to eye level|Looking straight down for long periods adds extra load to neck muscles.
                Use both hands for heavy pots or buckets|Sharing load across both arms reduces wrist and elbow strain.
                Pace garden or house chores with short rests|Breaking big tasks into shorter rounds helps prevent next-day flare-ups.
                Keep joints moving comfortably during mild aches|Gentle range-of-motion activity often helps stiffness more than full bed rest.
                Apply a cool or warm pack safely|Wrap packs in a cloth and limit use to brief periods; check skin comfort regularly.
                Avoid sleeping on a sagging mattress if possible|Even, comfortable support helps your spine rest overnight.
                Ask a clinician about persistent joint swelling|Hot, red, swollen, or steadily worsening joints deserve professional assessment.
                Build balance exercises into weekly routines|Standing safely on one leg near support helps protect ankles and lower fall risk.
                Report sudden numbness or leg weakness|Back pain paired with numbness, weakness, or bladder changes needs urgent care.
                Watch weight load on weight-bearing joints|Even modest weight support can noticeably reduce daily pressure on knees and hips.
                Avoid cracking joints forcefully|Gentle mobility movements are safer than forceful self-adjustments.
                Ask about bone health checks as you age|Clinicians can advise when screening for bone thinning is appropriate.
                Take a short stretch break after long drives|Stepping out briefly to loosen hips and back eases travel stiffness.
                Keep walkways clear when carrying laundry|Seeing your path clearly prevents sudden twists and back pulls.
                Notice activities that ease your discomfort|Sharing what helps and hurts makes physiotherapy or clinic visits more productive.
            """
        ),
        // 8. Skin & wound care (26)
        topic(
            category = "Skin & wound care",
            sourceName = "CDC: Preventing Skin Infections",
            sourceUrl = "https://www.cdc.gov/skin-infections/prevention/",
            entriesText = """
                Wash minor cuts promptly with clean water|Clean, running water and mild soap help remove dirt from everyday scrapes.
                Cover small wounds with a clean bandage|A dry dressing protects healing skin from dust, friction, and bacteria.
                Change dressings when wet or soiled|Clean, fresh bandages support smoother healing and lower infection risk.
                Watch wounds for spreading redness or warmth|Increasing swelling, pus, or throbbing pain should be checked by a clinician.
                Avoid picking at scabs or healing skin|Letting scabs lift naturally lowers scarring and keeps bacteria out.
                Keep fingernails trimmed and clean|Short, clean nails are less likely to scratch skin or trap dirt.
                Moisturize dry skin after bathing|Applying gentle lotion to slightly damp skin helps prevent cracking and itchiness.
                Use mild, unscented soap on sensitive skin|Harsh fragranced washes can strip natural oils and worsen irritation.
                Do not share towels, razors, or washcloths|Personal skin items can pass fungal or bacterial infections between people.
                Protect skin from harsh midday sun|Shade, wide-brimmed hats, loose clothing, and sunscreen help shield exposed skin.
                Dry skin folds carefully after washing|Keeping areas under arms, breasts, and between toes dry reduces fungal rashes.
                Wear sandals in shared wet shower areas|Simple footwear helps protect feet from common fungal skin infections.
                Wash hands before touching any dressing|Clean hands are the first step in keeping healing cuts infection-free.
                Check suspicious changing moles or spots|Any skin spot that grows, bleeds, or changes shape deserves a medical look.
                Cool minor kitchen burns under cool water|Use cool (not icy) running water for several minutes; avoid butter or toothpaste on burns.
                Seek urgent care for deep or animal bites|Deep punctures, burns, or bites often need professional cleaning and tetanus review.
                Treat itchy rashes gently without scratching|Scratching breaks the skin barrier and opens the door to secondary infection.
                Wash sweaty workout clothes promptly|Changing out of damp clothing reduces chafing and body breakouts.
                Choose breathable cotton fabrics in hot weather|Airy clothing lets sweat evaporate and keeps skin calmer.
                Check tetanus protection after outdoor cuts|A clinician can tell you if a tetanus booster is due after a dirty injury.
                Patch-test new skin creams first|Trying a tiny amount on the forearm helps catch irritation before full use.
                Avoid unlabelled skin-lightening creams|Some unregulated creams contain harmful steroids or mercury that damage skin and kidneys.
                Keep healing cuts out of dirty standing water|Floodwater or muddy ponds can introduce bacteria into open scrapes.
                Protect hands with gloves during rough chores|Simple gloves prevent splinters, dry cracks, and harsh detergent irritation.
                Seek prompt care if a diabetic cut appears|People with diabetes should have even small foot wounds checked early.
                Keep a basic clean first-aid pouch at home|Mild soap, clean gauze, plasters, and antiseptic help you respond right away.
            """
        ),
        // 9. Stress & emotional resilience (26)
        topic(
            category = "Stress & emotional resilience",
            sourceName = "WHO: Mental Health",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/mental-health-strengthening-our-response",
            entriesText = """
                Check in with your mood once a day|Naming how you feel in one word builds quiet self-awareness before stress piles up.
                Keep one small joy on your daily list|A cup of tea, music, or calling a friend gives the day a steady bright anchor.
                Set a gentle cut-off time for news|Constant alarming updates can keep your nervous system tense all evening.
                Try box breathing during tense moments|Inhale 4 seconds, hold 4, exhale 4, hold 4 to slow your stress response calmly.
                Break overwhelming tasks into one tiny step|Focusing on the very next 5-minute action helps replace paralysis with momentum.
                Step outside for daylight and fresh air|A brief walk outdoors often shifts racing thoughts more than staying at a desk.
                Write worries down before bedtime|Parking tomorrow's to-do list on paper helps your mind rest at night.
                Stay connected with one trusted friend|Regular light conversations cushion stress better than waiting for a crisis.
                Say no to non-essential extra pressure|Protecting a little margin in your week prevents quiet burnout.
                Limit comparing yourself on social media|Online highlights rarely reflect real everyday struggles and progress.
                Notice physical tension clues in your body|Tight jaw, shallow breathing, or headaches often signal stress before your mind does.
                Take a full lunch break away from work|Resting your brain midday supports calmer focus through the afternoon.
                Keep caffeine earlier in the day|Late coffee or strong tea can amplify jitters and make sleep lighter.
                Create a simple winding-down signal at night|Dim lights, stretching, or reading tells your brain it is time to slow down.
                Celebrate completed basics, not just big wins|Finishing a tough day, drinking water, or taking medicine all count.
                Ask directly for practical help when loaded|Clear small requests make it easier for family or friends to support you.
                Spend a few quiet minutes without screens|Letting your eyes and mind unplug briefly reduces mental clutter.
                Practise forgiving yourself after an off day|A rough day does not erase your progress; reset gently tomorrow morning.
                Move your body to release built-up tension|Even 10 minutes of dancing, stretching, or brisk walking lifts stress hormones.
                Notice patterns that drain or restore energy|Doing a little more of what restores you protects long-term resilience.
                Listen patiently to someone you care about|Warm connection supports emotional health on both sides of the conversation.
                Avoid using alcohol to cope with tension|It may feel relaxing briefly, yet it worsens sleep and stress the next day.
                Build predictable morning anchors|Making the bed, opening curtains, or hydrating grounds the start of the day.
                Give grief and worry room without rushing|Difficult feelings deserve kindness, time, and steady community support.
                Reach out to a professional when low mood lingers|Persistent sadness, anxiety, or loss of interest warrants caring medical support.
                Seek immediate help in an emotional crisis|Tell a trusted person or contact local emergency/mental health services right away.
            """
        ),
        // 10. Women's & reproductive health (26)
        topic(
            category = "Women's & reproductive health",
            sourceName = "WHO: Women's Health",
            sourceUrl = "https://www.who.int/health-topics/women-s-health",
            entriesText = """
                Track your cycle for personal awareness|Logging start dates and symptoms helps you spot personal changes worth discussing.
                Note unusually heavy or painful periods|Severe pain or bleeding that disrupts daily life deserves a clinical check.
                Eat iron-rich foods during menstrual weeks|Beans, dark leafy greens, meat, and vitamin C-rich fruits support iron stores.
                Ask about anaemia screening if tired often|Fatigue, dizziness, or pale inner eyelids can be signs worth checking with a blood test.
                Keep routine cervical screening on your radar|Ask your clinic which cervical cancer screening schedule fits your age.
                Learn about HPV vaccination options|WHO highlights HPV vaccination as a key tool to help prevent cervical cancer.
                Notice any new breast lumps or skin changes|Bring unfamiliar changes, dimpling, or discharge to a clinician promptly.
                Attend prenatal visits early if pregnant|Early antenatal care supports safer pregnancy monitoring for mother and baby.
                Ask about folic acid before planning pregnancy|Health professionals advise folate support before and early in pregnancy.
                Discuss medicines before trying to conceive|Some prescriptions need adjustments during pregnancy or breastfeeding.
                Keep gentle activity comfortable in pregnancy|Ask your antenatal clinician which exercises fit your stage safely.
                Know urgent pregnancy warning signs|Heavy bleeding, severe headache, vision changes, or fever need immediate care.
                Allow real recovery time after childbirth|Postnatal check-ups, rest, and emotional support are vital for new mothers.
                Seek support for low mood after delivery|Postpartum emotional changes are common and treatable with caring help.
                Practise safe, clean menstrual hygiene|Change menstrual products regularly and wash with clean water and gentle soap.
                Avoid scented douches inside the body|Harsh fragranced washes can disturb normal balance and irritate delicate skin.
                Discuss family planning options openly|A qualified clinician can explain safe choices that match your health goals.
                Know that cycle apps are not contraception|Simple calendar trackers record history and cannot guarantee safe days.
                Ask about menopause symptom support|Hot flushes, sleep changes, or mood shifts have practical management options.
                Support bone strength across all life stages|Calcium, vitamin D, and weight-bearing walking help protect bones long term.
                Drink enough water to ease urinary discomfort|Good hydration and timely bathroom breaks help lower urinary infection risk.
                Report unusual discharge or pelvic pain|Early treatment prevents complications and restores comfort faster.
                Protect emotional safety in relationships|Everyone deserves respectful care and safe access to trusted support services.
                Prioritize rest alongside caregiving duties|Caring for your own health helps you care sustainably for family and others.
                Schedule blood pressure checks in midlife|Heart health risks shift after menopause, making routine screening essential.
                Bring menstrual notes to gynaecological visits|Clear dates and symptom notes save time and help tailor care.
            """
        ),
        // 11. Healthy aging & mobility (26)
        topic(
            category = "Healthy aging & mobility",
            sourceName = "WHO: Ageing and Health",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/ageing-and-health",
            entriesText = """
                Keep muscles active with light resistance|Standing from a chair or light carries help preserve everyday strength as years pass.
                Practise balance near a sturdy counter|Brief daily balance practice supports steadier walking and confidence.
                Stay socially connected each week|Regular visits, calls, or community groups help protect memory and mood.
                Check vision and glasses regularly|Clear eyesight lowers trip hazards and keeps reading and walking enjoyable.
                Get hearing checked if conversations feel muffled|Hearing support keeps social life vibrant and reduces listening fatigue.
                Review all medicines annually with a clinician|Regular reviews help simplify doses and spot medicines that cause dizziness.
                Stand up slowly from bed or chairs|Pausing a few seconds lets blood pressure adjust and reduces lightheadedness.
                Eat enough protein at every main meal|Beans, eggs, fish, nuts, or dairy help maintain muscle strength over time.
                Keep hydrating even when thirst feels quieter|Older adults sometimes notice thirst later, so gentle routine sips help.
                Learn something new to keep minds engaged|Reading, puzzles, crafts, or new skills keep daily life curious and sharp.
                Keep feet and toenails comfortable|Good foot care makes daily walks safer and steadier at every age.
                Use supportive railings on stairs|Holding handrails adds effortless stability whenever steps are wet or busy.
                Plan routine health screenings yearly|Blood pressure, sugar, vision, and oral checks catch changes early.
                Keep moving with gentle hobbies you enjoy|Gardening, dancing, swimming, or market walks count as meaningful movement.
                Protect sleep routines as rhythms shift|Daylight in the morning and calm evenings help keep sleep steady.
                Check home lighting along night-time paths|Soft night lights help guide safe trips to the bathroom after dark.
                Report new memory changes gently and early|Early assessment helps uncover treatable causes like sleep, thyroid, or vitamin issues.
                Keep an updated emergency contact card|Easy-to-find contacts and a medicine list help in unexpected situations.
                Maintain dental health for comfortable eating|Healthy teeth or well-fitting dentures support enjoyable, nutritious meals.
                Stay up to date on recommended adult vaccines|Ask your clinic which vaccines protect against serious illness at your age.
                Pace outdoor heat exposure carefully|Rest in the shade and drink cool fluids during warm afternoons.
                Ask for mobility aids if helpful, not later|A properly fitted cane or walker supports independence and safer outings.
                Share life stories and laugh often|Warm intergenerational connection boosts emotional wellbeing for everyone.
                Avoid skipping meals when living alone|Simple batch cooking or shared meals make balanced eating easier.
                Mention dizziness or near-falls promptly|Even small slips are helpful clues your clinician can investigate early.
                Focus on independence and steady joy|Healthy aging is built from daily habits that keep life active and meaningful.
            """
        ),
        // 12. Home safety & injury prevention (26)
        topic(
            category = "Home safety & injury prevention",
            sourceName = "WHO: Falls",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/falls",
            entriesText = """
                Keep hallways and stairs free of clutter|Shoes, bags, and trailing cords on walkways are common causes of household trips.
                Wipe up kitchen and bathroom spills quickly|Dry floors right away to prevent sudden slips, especially on smooth tile.
                Secure loose rugs or remove curled edges|Slip-resistant backing keeps mats firmly anchored underfoot.
                Add bright lighting to stairways and entrances|Good visibility makes evening steps much safer for everyone at home.
                Keep a flashlight near the bed for outages|Easy light access avoids walking across dark rooms during power cuts.
                Store household cleaners in original bottles|Never pour chemicals into drink bottles where children might mistake them.
                Lock medicines and poisons up high|Child-resistant storage prevents accidental swallowing by curious toddlers.
                Turn pot handles inward on the stove|Pointing handles away from the front edge prevents accidental spills and burns.
                Keep hot drinks away from table edges|Placing mugs toward the center lowers scald risks around children.
                Use non-slip mats in the shower or tub|Extra grip helps steady bare feet on wet bathing surfaces.
                Check step stools instead of using chairs|Sturdy, flat footing is far safer than balancing on rolling or wobbly furniture.
                Keep electrical cords away from water|Dry, intact cables reduce shock hazards around sinks and laundry areas.
                Inspect sockets and plugs for heat or damage|Replace frayed wires or loose outlets promptly before they spark.
                Test smoke detectors if installed at home|Working alarms give vital extra seconds during a household fire.
                Plan safe exits during emergencies|Knowing two clear ways out helps families stay calm if needed.
                Store sharp knives safely out of reach|Dedicated racks or sheaths keep hands and children protected in kitchens.
                Keep first-aid supplies easy to locate|Having bandages, tape, and emergency numbers in one spot saves stressful minutes.
                Wear seatbelts on every car journey|Short trips account for many crashes; buckle up in front and back seats alike.
                Use helmets every time on motorbikes or bikes|Properly strapped helmets drastically lower serious head injury risk.
                Avoid checking your phone while walking or crossing|Focused eyes on traffic and uneven pavement prevent avoidable falls.
                Check water heaters or bath water temperature|Testing water warmth first protects young children and elders from scalds.
                Keep emergency numbers saved and written down|Posting local clinic, ambulance, and fire numbers helps everyone act quickly.
                Secure tall bookshelves or TVs if toddlers live inside|Anchoring heavy furniture prevents dangerous tipping accidents.
                Wear sturdy slippers instead of loose socks indoors|Good grip reduces slips on polished concrete or tiled floors.
                Keep yards free of broken glass or rusty metal|Quick periodic sweeps help protect barefoot children playing outside.
                Fix wobbly door steps and handrails early|Small home repairs prevent far bigger injuries over the coming year.
            """
        ),
        // 13. Tobacco-free & alcohol awareness (26)
        topic(
            category = "Tobacco-free & alcohol awareness",
            sourceName = "WHO: Tobacco",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/tobacco",
            entriesText = """
                Remember every smoke-free day brings benefits|Heart rate and circulation begin improving surprisingly soon after quitting tobacco.
                Write down your personal reason to stay smoke-free|Keeping family, breathing, or savings top of mind strengthens tough moments.
                Know that cravings usually peak and pass|Most urges fade within several minutes when you distract your hands and breathe slowly.
                Ask a clinician about proven quitting support|Counselling and approved therapies significantly boost quit success compared with going alone.
                Avoid triggering routines right after quitting|Changing your usual smoking spot or morning drink breaks automatic habits.
                Keep crunchy snacks or water handy for urges|Simple substitutes give your mouth and hands something healthy to do.
                Make your home and car 100% smoke-free|Zero indoor smoke protects non-smoking children, elders, and guests.
                Stay cautious about e-cigarettes and vaping|Nicotine products are still addictive and not risk-free for developing lungs.
                Check alcohol-free nights into your weekly plan|Regular drink-free days give your liver, sleep, and wallet a healthy reset.
                Alternate alcoholic drinks with plain water|Sipping water between drinks slows your pace and helps prevent dehydration.
                Eat a proper meal before drinking alcohol|Food slows alcohol absorption and helps reduce sharp spikes in blood alcohol.
                Measure actual pours instead of guessing|Standard servings are often smaller than restaurant or home glassfuls.
                Never mix alcohol with driving or motorbikes|Even small amounts slow reaction time and cloud judgment on the road.
                Check medicine labels for alcohol warnings|Some pain, sleep, and antibiotic medicines interact badly with alcohol.
                Avoid drinking alcohol during pregnancy|No amount of alcohol is considered safe during pregnancy for a developing baby.
                Notice how alcohol affects your sleep quality|Drinks close to bedtime often cause fragmented, less restful sleep later in the night.
                Skip keeping extra alcohol right on the counter|Out of sight helps reduce automatic evening habits after stressful days.
                Choose sparkling water with lime at gatherings|A refreshing non-alcoholic glass lets you enjoy social time comfortably.
                Track money saved from cutting tobacco or alcohol|Seeing real weekly savings makes healthy changes tangible and motivating.
                Be honest with your clinician about drinking|Accurate details help your doctor offer safe medication choices and real support.
                Notice if stress drives your urge to drink|Building non-alcohol stress resets protects long-term emotional balance.
                Treat a slip as feedback, not failure|Look at what triggered the moment, adjust your plan, and keep moving forward.
                Protect children from seeing tobacco as normal|Smoke-free adult habits strongly shape healthy choices in the next generation.
                Know smokeless tobacco still carries serious risks|Chewed tobacco also harms gums, teeth, and heart health over time.
                Ask trusted friends to back your quit goal|Positive social support makes healthier choices far easier to sustain.
                Reach out if cutting back feels difficult alone|Confidential health clinics and support lines offer judgment-free help.
            """
        ),
        // 14. Daily medication adherence habits (26)
        topic(
            category = "Daily medication adherence habits",
            sourceName = "U.S. FDA: Taking Medications as Prescribed",
            sourceUrl = "https://www.fda.gov/drugs/special-features/why-you-need-take-your-medications-prescribed-or-instructed",
            entriesText = """
                Pair daily doses with an existing anchor habit|Taking medicine right after brushing teeth or breakfast makes forgetting less likely.
                Use a weekly pill organizer if you take several|Sorting doses once a week helps you see clearly whether today's dose was taken.
                Confirm refills a few days before running out|Planning refills ahead prevents frustrating gaps in ongoing treatments.
                Set calm, clear phone reminders for each slot|Matching alarm labels to times builds a steady, stress-free routine.
                Record each dose right after you take it|Logging immediately avoids wondering later whether you already swallowed it.
                Keep a travel buffer when leaving town|Packing a few extra days of essential medicines helps handle unexpected delays.
                Keep medicines in carry-on bags when travelling|Checked luggage can be lost or exposed to extreme heat or cold.
                Ask about simpler dosing if schedules feel hard|Sometimes a clinician can switch to a once-daily option that fits your life better.
                Tell your doctor if cost affects your refills|Never silently stretch or skip doses; lower-cost alternatives may exist.
                Bring up side effects rather than quitting quietly|Your clinician can often adjust timing, food pairing, or dose to help you stay comfortable.
                Keep doses visible in a safe adult spot|A consistent spot away from children and steamy bathrooms supports daily memory.
                Separate morning and evening medicines clearly|Distinct containers reduce the chance of taking a bedtime tablet in the morning.
                Check if your pill needs food or empty stomach|Following timing instructions helps your body absorb the medicine properly.
                Use water rather than hot drinks to swallow pills|Plain room-temperature water is the safest companion for most tablets and capsules.
                Never crush or split tablets without checking|Extended-release or coated pills can work improperly if broken.
                Ask what "twice daily" means in clock hours|Spacing doses evenly (such as every 12 hours) keeps medicine levels steadier.
                Review your active list when a new drug starts|Checking the full list helps prevent accidentally doubling similar ingredients.
                Cross-check generic and brand names together|Knowing both names keeps you from taking the same medicine twice under two labels.
                Save a photo of your latest prescription safely|A private backup photo helps pharmacists clarify details during urgent visits.
                Check bathroom humidity before storing pills|Heat and steam can degrade tablets; a cool, dry cabinet is usually better.
                Involve a supportive family member if helpful|A gentle second pair of eyes can make complex regimens easier to follow.
                Ask a pharmacist to demonstrate liquid doses|Double-checking millilitre markings avoids accidental under- or overdosing.
                Keep track of "as-needed" doses too|Knowing how often you reach for relief medicine helps your clinician gauge control.
                Pause and double-check drowsy warning labels|Plan driving or machinery use carefully after starting medicines that cause sleepiness.
                Use Abby Medics history before follow-up visits|Bringing recorded adherence trends gives your care team clear real-world context.
                Celebrate consistency rather than perfection|If a dose is missed, follow safe advice calmly and return to your steady routine.
            """
        )
    )

    val all2027Tips: List<HealthTip> = tipTopics.flatMapIndexed { topicIndex, tipTopic ->
        tipTopic.entries.mapIndexed { entryIndex, entry ->
            HealthTip(
                id = "tip2027_${topicIndex + 1}_${entryIndex + 1}",
                title = entry.title,
                category = tipTopic.category,
                shortSummary = entry.summary,
                keyPoints = emptyList(),
                sourceName = tipTopic.sourceName,
                sourceUrl = tipTopic.sourceUrl,
                reviewedAt = REVIEW_DATE_2027,
                dateKey = ""
            )
        }
    }

    init {
        check(all2027Tips.size == TIP_COUNT_2027) {
            "Expected $TIP_COUNT_2027 health tips for 2027, but found ${all2027Tips.size}."
        }
    }
}
