package com.abbymedics.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object HealthTipsRepository {
    private const val REVIEW_DATE = "2026-10-30"
    private const val TIP_COUNT = 366

    private data class TipContent(val title: String, val summary: String)
    private data class TipTopic(
        val category: String,
        val sourceName: String,
        val sourceUrl: String,
        val entries: List<TipContent>
    )

    private fun topic(category: String, sourceName: String, sourceUrl: String, entriesText: String): TipTopic {
        val entries = entriesText.trimIndent().lines().filter { it.isNotBlank() }.map { row ->
            val columns = row.split('|', limit = 2)
            require(columns.size == 2) { "Invalid health tip entry: $row" }
            TipContent(columns[0].trim(), columns[1].trim())
        }
        return TipTopic(category, sourceName, sourceUrl, entries)
    }

    private val tipTopics = listOf(
        topic(
            category = "Medicine safety",
            sourceName = "U.S. FDA: Use Medicines Wisely",
            sourceUrl = "https://www.fda.gov/consumers/womens-health/use-medicines-wisely",
            entriesText = """
                Keep a current medicine list|Write down the name of each prescription and nonprescription medicine you use.
                Include vitamins and supplements|Add vitamins, herbal products, and supplements to the list you share with clinicians.
                Carry your medicine list|Keep the list somewhere you can bring to appointments or urgent care.
                Read the label each time|Check the medicine name and directions on the package before using it.
                Ask when directions are unclear|A pharmacist or prescriber can explain instructions you do not understand.
                Follow the directions you were given|Do not change the amount or timing of a medicine without advice from your care team.
                Do not share prescription medicines|A medicine prescribed for one person may be unsafe for someone else.
                Do not use another person's prescription|Ask a pharmacist or clinician about your own symptoms and options.
                Ask before stopping a prescribed medicine|Contact the prescriber before deciding to stop or change treatment.
                Tell clinicians about allergies|Share medicine allergies and past reactions with your pharmacist and care team.
                Learn each medicine's name|Knowing the name helps you check labels and ask clear questions.
                Keep medicines in their labelled containers|Original packaging helps identify the contents and directions.
                Check the label before every dose|Confirm that the package is the medicine you intended to take.
                Use good light when handling medicines|The FDA advises against taking medicines in the dark where labels are hard to see.
                Read warning information|Check the package warnings and ask a pharmacist when a warning is not clear.
                Ask before adding a supplement|Tell your clinician or pharmacist before starting a vitamin, herb, or supplement.
                Share pregnancy or breastfeeding information|Ask a health professional whether a medicine is suitable during pregnancy or breastfeeding.
                Report unexpected effects|Tell your prescriber or pharmacist about new or troubling effects after using a medicine.
                Use the measuring device supplied|For liquid medicines, use the dosing device that comes with the product or ask a pharmacist.
                Store medicines as the label says|Storage instructions can differ, so check each product's packaging.
                Keep medicines away from children|Store medicines safely out of children's reach and sight.
                Do not combine medicines in one bottle|Keeping products in their own labelled containers reduces mix-ups.
                Ask a pharmacist how to dispose of unused medicine|Safe disposal options depend on the medicine and local services.
                Check expiry dates|Ask a pharmacist what to do with medicine that is expired or looks damaged.
                Keep your pharmacy's contact details|A pharmacist can answer questions about directions, storage, or possible side effects.
                Ask what to do after a missed dose|Do not double a dose unless your prescriber or product instructions say to.
                Tell each provider about all your medicines|Sharing a complete list helps the care team review your treatment.
            """
        ),
        topic(
            category = "Food safety",
            sourceName = "WHO: Five Keys to Safer Food",
            sourceUrl = "https://www.who.int/activities/promoting-safe-food-handling/five-key-to-safer-food/",
            entriesText = """
                Wash hands before food preparation|Clean hands before handling ingredients and during food preparation when needed.
                Clean food-contact surfaces|Wash and sanitize counters and equipment used to prepare food.
                Keep kitchen tools clean|Wash knives, boards, and utensils after they have been used for food preparation.
                Protect food from pests|Keep food and preparation areas protected from insects and animals.
                Separate raw meat from ready-to-eat food|Keep raw meat, poultry, and seafood away from cooked and ready-to-eat items.
                Use separate boards for raw foods|Separate equipment helps prevent raw food juices reaching other ingredients.
                Store raw foods in containers|Containers help keep raw foods and their juices apart from prepared foods.
                Keep raw juices off other foods|Clean spills from raw meat, poultry, or seafood before preparing other ingredients.
                Cook meat and poultry thoroughly|WHO advises thorough cooking, especially for meat and poultry.
                Cook eggs and seafood thoroughly|These foods should be cooked thoroughly as part of WHO's food-safety guidance.
                Reheat cooked food thoroughly|Heat leftovers thoroughly before serving them again.
                Bring soups and stews to a boil|WHO notes boiling soups and stews helps ensure they are heated thoroughly.
                Use a food thermometer if available|A thermometer can help check that food has reached a safe temperature.
                Do not leave cooked food out for hours|WHO advises against leaving cooked food at room temperature for more than two hours.
                Refrigerate perishable food promptly|Cold storage slows the growth of many microorganisms in food.
                Keep the refrigerator cold|WHO recommends keeping refrigerated food preferably below 5°C.
                Do not keep refrigerated food indefinitely|Refrigeration slows some microbial growth but does not make food safe forever.
                Do not thaw frozen food on the counter|WHO advises against thawing frozen food at room temperature.
                Use safe water for food and drinks|Choose safe water or treat water to make it safe before use.
                Wash produce with safe water|Wash fruits and vegetables, especially when they will be eaten raw.
                Choose fresh ingredients|Select fresh and wholesome raw materials when possible.
                Choose pasteurized milk|WHO recommends foods processed for safety, such as pasteurized milk.
                Check expiry dates on food|Do not use food beyond its expiry date.
                Keep food covered after preparation|Covering food helps protect it from contamination by pests and the environment.
                Clean reusable cloths and sponges|Wash items used to wipe food-preparation surfaces regularly.
                Wash hands after using the toilet|Clean hands before returning to food preparation.
                Store cooked and raw foods separately|Use separate containers to prevent contact between raw and prepared food.
            """
        ),
        topic(
            category = "Nutrition",
            sourceName = "WHO: Healthy Diet",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/healthy-diet",
            entriesText = """
                Aim for variety across food groups|A varied diet can help provide a range of nutrients.
                Add fruits and vegetables where available|WHO encourages fruit and vegetables as part of a healthy diet.
                Include beans or other pulses|Pulses are one of WHO's recommended food groups for a varied diet.
                Choose whole grains when possible|Whole grains such as unprocessed maize, millet, oats, or brown rice can form part of a healthy diet.
                Mix colours and types of produce|Different fruits and vegetables contribute variety to meals.
                Use locally available nutritious foods|Healthy diets can reflect local foods, culture, and availability.
                Keep fruit juice portions in mind|Fruit juice can contain free sugars, so WHO advises limiting its consumption.
                Notice added sugars in drinks|Sugary drinks can contribute free sugars to the diet.
                Limit free sugars over time|WHO advises keeping free sugars below 10% of total daily energy intake.
                Prefer water to a sugary drink sometimes|Replacing a sugary drink with water can reduce free sugar intake.
                Read ingredient and nutrition labels|Labels can help you compare sugar, salt, and fat in packaged foods.
                Include dietary fibre sources|Fruits, vegetables, pulses, and whole grains provide dietary fibre.
                Add pulses to a meal|Beans, lentils, chickpeas, and peas are examples of pulses.
                Make room for vegetables in familiar dishes|Vegetables can be part of many local meal patterns.
                Choose a range of protein foods|WHO describes a varied diet that includes lean sources of protein.
                Limit foods high in salt|WHO advises limiting foods high in sodium as part of a healthy diet.
                Compare packaged foods for sodium|Looking at labels may help identify lower-sodium options.
                Limit foods high in unhealthy fats|WHO advises limiting foods high in unhealthy fats.
                Choose unsaturated fats when suitable|Fish, avocado, nuts, and some plant oils contain unsaturated fats.
                Keep highly processed foods occasional|Many highly processed foods are high in salt, sugar, or unhealthy fats.
                Plan a simple balanced meal|A meal can include a staple food plus vegetables, pulses, or another protein source.
                Make changes that fit your routine|Sustainable food choices can be adapted to personal and cultural needs.
                Avoid replacing sugar with non-sugar sweeteners as a health fix|WHO advises reducing free sugars without relying on non-sugar sweeteners.
                For ages over ten, include produce through the day|WHO's general target is at least 400 g of fruits and vegetables per day for people older than ten.
                For young children, needs differ by age|WHO's fruit and vegetable targets are lower for children under ten and vary by age.
                Ask for nutrition advice for a health condition|A clinician or dietitian can adapt general advice to your needs.
            """
        ),
        topic(
            category = "Physical activity",
            sourceName = "WHO: Physical Activity",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/physical-activity",
            entriesText = """
                Some movement is better than none|WHO says any amount of physical activity is better than none.
                Walking counts as physical activity|Walking is one way to add movement to daily life.
                Household tasks involve movement|Movement during domestic activities counts as physical activity.
                Active travel can add movement|Walking or cycling to a destination can contribute to activity.
                Break up long sitting periods|Replacing some sedentary time with movement can benefit health.
                Start with an amount that feels manageable|WHO advises people to build activity gradually if they are below recommendations.
                Increase activity step by step|Gradually add frequency, intensity, or duration when appropriate.
                Choose activities you enjoy|Enjoyable activity can be easier to include in a regular routine.
                Adults have weekly activity guidance|WHO recommends adults aim for 150–300 minutes of moderate activity weekly, or an equivalent combination.
                Vigorous activity is another option for some adults|WHO guidance includes 75–150 minutes of vigorous activity weekly for adults.
                Strengthening activity is part of adult guidance|WHO recommends adults include muscle-strengthening activity on two or more days each week.
                Activity can happen in short opportunities|Movement can be spread through transport, work, home, and leisure.
                Take a movement break during desk time|Stand, stretch, or walk briefly when it is practical to interrupt sitting.
                Try a short walk after a long sitting period|A little movement can replace part of a sedentary stretch.
                Use stairs when it is safe and comfortable|Everyday movement can contribute to overall activity.
                Dance can be a way to move|Recreation and play are among the ways people can be active.
                Gardening involves physical movement|Work and domestic activity can count toward daily movement.
                Adapt activity to your abilities|WHO guidance includes people living with chronic conditions and disabilities.
                Ask a clinician about activity concerns|A health professional can help adapt movement to your condition.
                Make movement part of a commute|Walking or wheeling for part of a journey can add activity.
                Invite a friend for a walk|Social activities can also include movement.
                Avoid judging progress by one day|WHO emphasizes regular activity across the week and that every amount counts.
                Older adults can adapt movement too|WHO provides guidance for older adults, including people with limited mobility.
                Replace screen time with light movement when possible|Even light activity can be a useful alternative to sitting.
                Add movement gradually after a break|A gradual return can make it easier to build a routine.
                Choose a safe place to be active|Access to safe and enjoyable activity opportunities matters.
            """
        ),
        topic(
            category = "Hydration",
            sourceName = "NHS: Water, Drinks and Hydration",
            sourceUrl = "https://www.nhs.uk/Live-well/eat-well/food-guidelines-and-food-labels/water-drinks-nutrition/",
            entriesText = """
                Sip fluids through the day|The NHS gives 6–8 cups or glasses daily as a general guide for most people.
                Water is a useful everyday drink|Water contributes to daily fluid intake without added free sugars.
                Other drinks add to fluid intake|Tea, coffee, milk, and some other drinks can contribute fluids.
                Fluid needs are not identical|Weather, activity, health, and other circumstances can change how much a person needs.
                Drink more when the weather is hot|The NHS notes people may need more fluids in hot environments.
                Remember fluids during exercise|The NHS says people may need extra fluids during physical activity.
                Keep a drink within reach|Having a drink nearby can make regular sipping easier.
                Choose water when you are thirsty|Water is a straightforward option for regular hydration.
                Notice how much fluid you drink|A simple daily check can help you remember to drink regularly.
                Include drinks with meals|Regular meals can be a convenient time to have a drink.
                Carry water when travelling|A bottle can help you access fluids while away from home.
                Choose drinks that suit your needs|Different people may need different drinks or amounts.
                Do not treat the 6–8 glass guide as a prescription|It is general advice and can vary with individual health needs.
                Follow a clinician's fluid limit|Some conditions require a care team to set a personal fluid amount.
                Ask about fluid needs if you are unwell|Illness can affect how much you need to drink.
                Include water-rich foods|Some foods also contain fluid and contribute to intake.
                Check drink labels for added sugar|Some sweetened drinks contain a lot of free sugars.
                Replace a sweet drink with water sometimes|This can lower the amount of free sugar you drink.
                Drink regularly on a warm day|Do not wait until the end of the day to think about fluids.
                Plan a drink break during outdoor work|Heat and activity can increase fluid needs for some people.
                Keep safe drinking water available|Use a safe water source for drinking and preparing food.
                Follow local advice about water treatment|If water safety is uncertain, follow local public health guidance.
                Older adults may need reminders to drink|Ask a healthcare professional for advice if hydration is a concern.
                Do not use thirst alone to set a medical fluid target|Ask a clinician if you have a condition affecting fluid needs.
                Check what counts toward a fluid limit|A care team can clarify whether certain foods or drinks count.
                Make regular drinking part of your routine|Pairing a drink with daily activities can help you remember.
            """
        ),
        topic(
            category = "Sleep",
            sourceName = "CDC: About Sleep",
            sourceUrl = "https://www.cdc.gov/sleep/about/",
            entriesText = """
                Sleep recommendations depend on age|CDC guidance gives different recommended ranges for children, teens, and adults.
                Adults aged 18–60 need at least seven hours|This is the CDC's recommended minimum for that age group.
                Teens generally need more sleep than adults|CDC guidance recommends 8–10 hours for ages 13–17.
                School-age children need more sleep|CDC recommends 9–12 hours for children aged 6–12.
                Older adults still need regular sleep|CDC lists 7–9 hours for ages 61–64 and 7–8 hours from age 65.
                Keep a steady sleep schedule|Going to bed and waking at similar times can support good sleep habits.
                Make the bedroom quiet|A quieter sleep space can support better rest.
                Keep the sleep space comfortable|CDC suggests a relaxing bedroom at a comfortable, cool temperature.
                Turn off devices before bedtime|CDC suggests turning off electronic devices at least 30 minutes before bed.
                Avoid large meals right before sleep|CDC lists avoiding large meals before bedtime as a sleep habit.
                Be mindful of evening caffeine|CDC suggests avoiding caffeine in the afternoon or evening.
                Avoid alcohol close to bedtime|CDC lists avoiding alcohol before bedtime among better sleep habits.
                Make time to wind down|A relaxing routine can help prepare for sleep.
                Use the bed mainly for sleep|A quiet, relaxing bedroom environment can help distinguish rest from activity.
                Get regular physical activity when able|CDC includes regular exercise among habits that can improve sleep.
                Keep your room dark if possible|A dark sleep environment can make it easier to rest.
                Reduce nonessential noise at night|Silencing alerts may help keep the sleep space quieter.
                Put a phone away from the bed|Turning off devices before bed can reduce interruptions.
                Notice sleep quality as well as hours|CDC describes good sleep as both sufficient and refreshing.
                Keep a simple sleep note if problems continue|Writing down sleep patterns can help you describe the issue to a clinician.
                Talk to a healthcare professional about ongoing sleep problems|CDC advises discussing persistent sleep difficulties with a provider.
                Protect a regular wake-up time|A consistent wake time can support a steady routine.
                Make your room relaxing|A calming sleep environment is one of CDC's suggested sleep habits.
                Avoid using bedtime to catch up on work|A quiet, relaxing bedroom is more suited to sleep.
                Remember naps do not replace age-specific guidance|Sleep recommendations depend on age and include total daily sleep.
                Ask for help if sleep affects daily life|A clinician can help assess persistent sleep or daytime tiredness.
            """
        ),
        topic(
            category = "Mental well-being",
            sourceName = "WHO: Doing What Matters in Times of Stress",
            sourceUrl = "https://tdr.who.int/home/our-work/global-engagement/9789240003927",
            entriesText = """
                Try a brief grounding exercise|WHO's stress guide includes grounding skills that can be practised in a few minutes.
                Notice what is around you|Grounding can begin by paying attention to sights, sounds, and physical sensations.
                Name a difficult feeling|WHO describes noticing and naming emotions as one self-help skill.
                Make room for emotions|A difficult feeling can be noticed without needing to fight it immediately.
                Unhook from an unkind thought|WHO's guide includes ways to step back from difficult thoughts.
                Notice when a thought is only a thought|Stepping back can help you choose how to respond to it.
                Choose one action that matters to you|WHO's guide encourages acting in line with personal values.
                Take one small values-based step|A meaningful action can be small and practical.
                Practise kindness toward yourself|Self-kindness is one of the skills in WHO's stress guide.
                Speak to someone you trust|WHO advises talking to a trusted person when experiencing mental distress.
                Ask for professional support when needed|WHO recommends seeking professional help if you feel you need it.
                Set aside a few quiet minutes|WHO's self-help guide says the techniques can be practised briefly each day.
                Focus on one thing you can do now|A small next step may be easier than trying to solve everything at once.
                Take a moment to reconnect with your surroundings|A grounding pause can bring attention back to the present moment.
                Let a feeling be present without judging yourself|Making room for emotions is one of WHO's described practices.
                Be supportive when someone shares a concern|Listening kindly can help a person feel less alone.
                Keep a simple routine during stressful periods|Small daily actions can give structure when circumstances feel difficult.
                Notice a thought that is being unkind|WHO's guide includes unhooking from unkind thoughts as a coping tool.
                Ask what matters to you today|Values can help guide one useful action.
                Take a short pause before reacting|A brief pause can create space to choose a response.
                Use a WHO stress exercise as a guide|The illustrated guide offers structured self-help practices and audio exercises.
                Practise a skill at a convenient time|WHO notes the exercises can be practised in a few minutes each day.
                Reach out if distress is worsening|A trusted person or health professional can help you find support.
                Do not expect one exercise to fix every problem|Self-help skills complement support and care; they are not a guarantee.
                Look for one kind action you can take|WHO's guide includes engaging with kindness as a coping skill.
                Give yourself permission to seek help|Professional care is appropriate when self-help is not enough.
            """
        ),
        topic(
            category = "Everyday infection prevention",
            sourceName = "CDC: Protect Yourself and Others from Respiratory Viruses",
            sourceUrl = "https://www.cdc.gov/covid/prevention/",
            entriesText = """
                Keep your hands clean|Good hygiene is one of CDC's core ways to lower the risk of respiratory infections.
                Cover coughs and sneezes|Use a tissue or your elbow to help reduce the spread of respiratory droplets.
                Throw away used tissues|Dispose of a used tissue and clean your hands afterward.
                Improve indoor air when possible|Opening windows or using cleaner-air strategies can reduce indoor virus particles.
                Consider cleaner air in shared rooms|Fresh outdoor air or air filtration can be part of respiratory virus prevention.
                Stay home when respiratory symptoms begin|CDC advises staying home and away from others when sick with a respiratory virus.
                Return to usual activities gradually|Follow current public health guidance when symptoms are improving.
                Use a well-fitting mask when appropriate|Masks can be an added precaution to help reduce spread in some situations.
                Keep distance when someone is ill|Distance can be an extra step to reduce the chance of respiratory virus spread.
                Clean frequently touched surfaces|Regular cleaning is part of CDC hygiene guidance during respiratory virus season.
                Ask about vaccines recommended for you|Vaccination is one of CDC's core respiratory virus prevention strategies.
                Use extra precautions around people at higher risk|Consider added prevention steps when someone is more likely to become seriously ill.
                Wash hands after coughing or sneezing|Clean hands after respiratory secretions to help prevent spread.
                Avoid touching your face with unclean hands|Clean hands reduce transfer of germs from hands to the face.
                Use hand sanitizer if washing is unavailable|Follow the product instructions when using sanitizer.
                Keep sanitizer where it is easy to reach|Convenient access can make hand hygiene easier when away from a sink.
                Bring fresh air into shared spaces|Ventilation is one of CDC's cleaner-air strategies.
                Open a window when safe and practical|Fresh air can help improve indoor air quality.
                Spend time outdoors when appropriate|Outdoor air generally disperses respiratory particles more than crowded indoor air.
                Avoid close contact while you are sick|Staying away from others when ill helps reduce opportunities for spread.
                Follow local guidance during outbreaks|Public health advice can change with local conditions.
                Keep prevention supplies available|Tissues, soap, and sanitizer can support everyday hygiene.
                Use a tissue once|A fresh tissue avoids reusing one contaminated with respiratory secretions.
                Clean your hands before preparing food|Hand hygiene also helps reduce transfer of germs to food.
                Talk to a clinician if symptoms are severe or worrying|Health professionals can advise when illness needs assessment.
                Protect others while recovering|Follow current guidance on masking, distance, and return to activities.
            """
        ),
        topic(
            category = "Oral health",
            sourceName = "WHO: Oral Health",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/oral-health",
            entriesText = """
                Brush twice a day|WHO encourages brushing twice daily with fluoride-containing toothpaste.
                Choose toothpaste with fluoride|WHO describes fluoride toothpaste as part of oral disease prevention.
                Brush gently and reach every surface|Take time to clean the front, back, and chewing surfaces of your teeth.
                Make brushing part of morning and evening routines|A regular routine can help you remember twice-daily brushing.
                Limit frequent sugary snacks|Free sugars contribute to risk factors for tooth decay.
                Check drinks for free sugars|Sweetened drinks can add sugars that affect oral health.
                Choose water between meals when possible|Water avoids adding free sugars to the mouth.
                Keep regular oral hygiene habits|Daily brushing is part of preventing common oral diseases.
                Ask a dentist about your toothpaste|A dental professional can advise on fluoride products for your age and needs.
                Seek dental advice for persistent tooth pain|Ongoing pain should be assessed by a dental professional.
                Do not ignore bleeding or swollen gums|A dentist can assess gum symptoms and suggest appropriate care.
                Ask about oral health during routine care|Oral health is part of overall health and well-being.
                Avoid tobacco to protect oral health|Tobacco use is a risk factor for oral disease.
                Limit harmful alcohol use|Alcohol use is among the risk factors WHO identifies for oral diseases.
                Reduce sugary foods where practical|Lowering free sugar intake can support oral health.
                Include oral care in family routines|WHO encourages oral health promotion in families and communities.
                Help children learn brushing habits|Ask a dental professional for age-appropriate support with children's oral care.
                Use the amount of toothpaste recommended on its label|Product instructions and professional advice can guide safe use.
                Keep a toothbrush for your own use|Personal oral hygiene tools should not be shared.
                Replace a damaged toothbrush|A worn or damaged brush may be harder to use effectively.
                Ask for care if a mouth sore does not heal|A dental or health professional can assess persistent mouth changes.
                Report difficulty chewing or swallowing|These problems can affect eating and deserve professional attention.
                Do not use brushing to delay dental care|Pain, injury, or other symptoms may need an examination.
                Make dental care accessible for children|Ask local health services about preventive oral care options.
                Ask for help if cost delays dental care|A local clinic may explain available oral health services.
                Include mouth health in your health history|Tell clinicians about ongoing oral symptoms and dental treatment.
            """
        ),
        topic(
            category = "Eye care",
            sourceName = "American Optometric Association: Computer Vision Syndrome",
            sourceUrl = "https://www.aoa.org/healthy-eyes/eye-and-vision-conditions/computer-vision-syndrome/20-20-20-rule?sso=y",
            entriesText = """
                Try the 20-20-20 screen break|Every 20 minutes, look about 20 feet away for at least 20 seconds.
                Look into the distance during a screen break|Changing focus away from a nearby screen gives your eyes a pause.
                Set a reminder to take screen breaks|A timer can help you remember the 20-20-20 routine.
                Blink during screen use|Remembering to blink can help reduce dryness during prolonged screen work.
                Keep your screen about an arm's length away|AOA suggests a viewing distance of roughly 20–28 inches for computer screens.
                Place the screen slightly below eye level|AOA suggests the screen center sit about 15–20 degrees below eye level.
                Reduce glare on your screen|Adjusting the screen position or lighting may make viewing more comfortable.
                Match screen brightness to the room|Avoid a screen that is much brighter or darker than its surroundings.
                Take a longer pause after prolonged close work|Regular breaks interrupt continuous near focusing.
                Use a comfortable viewing distance|Move a device farther away if you are holding it very close to your face.
                Adjust text size instead of leaning in|Larger text may let you keep a more comfortable screen distance.
                Check your posture while using a device|A comfortable setup can reduce the urge to move very close to the screen.
                Avoid reflections on the display|Change the screen angle or nearby lighting if reflections make reading difficult.
                Keep screens clean|A clean display can make text and images easier to see.
                Use breaks as a chance to stretch|A screen break can also interrupt a long period of sitting.
                Look at something far away, not another screen|A distant view gives your eyes a break from near focus.
                Give your eyes a rest during long tasks|Schedule brief pauses during computer, tablet, or phone use.
                Notice recurring eye discomfort|Frequent discomfort is a reason to review your setup or ask for advice.
                Ask an eye-care professional about persistent symptoms|Ongoing blurred vision, pain, or discomfort deserves professional assessment.
                Update your vision prescription when advised|An eye-care professional can check whether your correction suits your needs.
                Use the 20-20-20 rule as a reminder, not a diagnosis|The rule is a practical screen-break suggestion, not a treatment for eye disease.
                Take breaks during phone use too|Close-up phone viewing can also be interrupted with short distance breaks.
                Avoid holding a device at an uncomfortable angle|Move the screen to a position that lets you sit comfortably.
                Make screen breaks part of meetings|Look away from the display during natural pauses when possible.
                Watch for symptoms that persist off-screen|Persistent symptoms may have causes that need an eye examination.
                Ask for an eye check if screen changes do not help|A professional can assess symptoms that continue despite adjustments.
            """
        ),
        topic(
            category = "Hearing care",
            sourceName = "WHO: Safe Listening",
            sourceUrl = "https://www.who.int/news-room/questions-and-answers/item/deafness-and-hearing-loss-safe-listening",
            entriesText = """
                Keep headphone volume below 60%|WHO suggests keeping personal audio volume below 60% of maximum.
                Lower the volume in noisy places|A quieter setting can reduce the urge to raise headphone volume.
                Take breaks from loud audio|WHO advises giving your ears frequent breaks from loud sounds.
                Limit time around loud sounds|Both sound level and exposure duration affect hearing risk.
                Move away from loudspeakers|Increasing distance from a sound source can reduce exposure.
                Wear ear protection in noisy venues|Earplugs or other hearing protectors can help reduce loud sound exposure.
                Use well-fitting headphones|A good fit can make it easier to listen without raising the volume.
                Consider noise-cancelling headphones|They can reduce background noise and the need to turn audio up.
                Use device volume-limiting features|Some devices can help you keep listening levels lower.
                Check the sound-level monitor on your device|Monitoring features can help you notice prolonged loud exposure.
                Keep music at the lowest comfortable level|Lower volume reduces sound exposure.
                Leave a noisy area during breaks|Quiet breaks give your ears a rest from loud environments.
                Protect hearing at work|Ask about suitable hearing protection if your work is noisy.
                Take quiet breaks during loud events|Time away from high sound levels reduces total exposure.
                Do not stand beside loud machinery if avoidable|WHO advises staying away from strong sound sources.
                Notice ringing in your ears|Persistent tinnitus is a reason to consult a hearing professional.
                Ask for a hearing check if conversation becomes difficult|A hearing professional can assess changes in hearing.
                Pay attention to trouble hearing high-pitched sounds|WHO lists this as a possible warning sign of hearing loss.
                Avoid turning up audio to compete with traffic noise|Wait until you are in a quieter place to listen.
                Use ear protection at concerts or sports events|Earplugs can reduce exposure in loud entertainment venues.
                Reduce listening time as volume rises|Safe listening duration decreases as sound intensity increases.
                Choose quieter activities between noisy ones|Quiet time can lower your total exposure to loud sound.
                Set a personal volume limit|A device setting can help prevent accidental increases.
                Keep headphones at a moderate level for children|Ask a hearing professional for age-appropriate advice.
                Tell a clinician about persistent ear ringing|They can help assess possible causes and next steps.
                Get help if hearing changes suddenly|Prompt professional advice is important for a sudden change in hearing.
            """
        ),
        topic(
            category = "Vaccination",
            sourceName = "WHO: What Is Vaccination?",
            sourceUrl = "https://www.who.int/news-room/questions-and-answers/item/vaccines-and-immunization-what-is-vaccination",
            entriesText = """
                Check which vaccines are due for you|A health worker can advise using the schedule recommended in your country.
                Keep vaccination records together|A vaccination card helps you and your health worker see which doses are recorded.
                Bring the vaccination card to appointments|Records help a health worker review what may be due.
                Ask a health worker when the next dose is due|Schedules vary by age, vaccine, and country.
                Ask questions about a vaccine before receiving it|A health worker can explain expected benefits and possible reactions.
                Use trusted sources for vaccine information|WHO recommends seeking reliable evidence-based sources and health-worker advice.
                Report an unexpected reaction after vaccination|WHO advises consulting a health worker about unexpected reactions.
                Expect that some mild reactions can occur|WHO notes that minor, short-lived effects such as a sore arm or mild fever may happen.
                Ask what side effects need attention|A health worker can explain when to seek care after vaccination.
                Do not rely on a friend's schedule|Vaccination needs and schedules depend on the person and national guidance.
                Ask about missed vaccine doses|A local health worker can advise how to continue a schedule.
                Keep children's vaccine records safe|Caregivers can bring records to child health visits for review.
                Ask before skipping a recommended appointment|A health worker can discuss timing and the reason for a dose.
                Confirm the next appointment date|Write down the date given by the vaccination service.
                Tell the health worker about a previous reaction|This helps them advise you about future vaccination.
                Ask about vaccination if you are unsure|A health worker can explain recommendations for your age and situation.
                Do not use a general app to set your vaccine schedule|Follow the advice of your local health service and national schedule.
                Ask about vaccines during routine care|Routine appointments are an opportunity to review records.
                Keep vaccine information private but accessible|Store records where you can find them when care is needed.
                Share a child's vaccine card with the caregiver|A caregiver taking a child to care should have the available records.
                Verify clinic hours before travelling for vaccination|Local services can confirm when vaccination is available.
                Ask whether several vaccines can be given together|A health worker can explain what is recommended at that visit.
                Learn where to report an unexpected reaction|Ask the health service how to contact them after vaccination.
                Avoid changing vaccine dates based on online rumours|Confirm schedule questions with a health worker.
                Ask for an explanation in a language you understand|You should be able to ask questions and understand the information given.
                Keep a reminder for the next scheduled visit|A calendar reminder can help you return on the date provided by the clinic.
            """
        ),
        topic(
            category = "Heat safety",
            sourceName = "WHO: Heat and Health",
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/climate-change-heat-and-health",
            entriesText = """
                Seek shade during very hot weather|WHO advises staying in the shade to reduce heat exposure.
                Avoid strenuous activity at the hottest time|Plan outdoor exertion for cooler times when possible.
                Spend time in a cooler place|WHO suggests finding a cool place for part of the day during heat.
                Wear light, loose-fitting clothing|Loose clothing can help your body stay cooler.
                Take a cool shower if overheated|Cooling the body with a shower or bath is among WHO's heat advice.
                Use a damp cloth to cool your skin|WHO suggests wetting the skin with a cloth or spray during hot weather.
                Drink fluids regularly in the heat|Follow personal medical advice if you have a fluid restriction.
                Check on older neighbours during a heatwave|Older people can be more vulnerable to high temperatures.
                Check on people living alone in hot weather|A brief check-in can help someone get support if they feel unwell.
                Pay extra attention to chronic conditions during heat|Heat can worsen some existing health conditions.
                Keep children out of parked vehicles|Vehicle temperatures can rise quickly, creating danger.
                Keep pets out of parked vehicles|Never leave animals in parked vehicles during hot weather.
                Follow official heat alerts|Local warnings can help you plan for dangerous temperatures.
                Cool your home when outdoor air is cooler|WHO suggests using cooler night air when it is safe to do so.
                Block direct sunlight indoors during the day|Closing blinds or shutters can reduce heat entering a room.
                Turn off unused electrical devices|Devices can add heat inside a home.
                Choose lighter bedding in hot weather|Light bed linen can help avoid heat build-up.
                Move activity to a cooler part of the day|Timing activity away from peak heat can reduce exposure.
                Learn signs that someone may be unwell from heat|Dizziness, weakness, or intense thirst can be warning signs.
                Move to a cool place if feeling dizzy or weak|WHO advises getting out of the heat and seeking help if symptoms are concerning.
                Seek urgent help for confusion or unconsciousness in heat|Severe symptoms require immediate medical attention.
                Ask your clinician how medicines affect heat|Some conditions or medicines can affect heat response or fluid balance.
                Do not change medicine because of hot weather without advice|Ask the treating clinician or pharmacist about storage and heat concerns.
                Check whether medicine needs special storage|Follow the package and ask a pharmacist if heat may affect a product.
                Avoid swimming alone during hot weather|WHO notes drowning risk when people use water to cool off.
                Plan how to contact help during extreme heat|Know how to reach local health services if someone becomes seriously unwell.
            """
        ),
        topic(
            category = "Preparing for a health visit",
            sourceName = "MedlinePlus: Make the Most of Your Doctor Visit",
            sourceUrl = "https://www.medlineplus.gov/ency/patientinstructions/000860.htm",
            entriesText = """
                Write down your questions before an appointment|A short list can help you remember what you want to discuss.
                Note new symptoms before your visit|Write down when a symptom started and what changes it.
                Bring a current medicine list|Include prescriptions, nonprescription medicines, vitamins, and supplements.
                Mention medicine side effects|Tell your provider if you noticed a new effect after starting a medicine.
                Share your allergies|Tell the care team about past or current allergies and reactions.
                Mention previous surgeries|Past procedures can be relevant to a new health concern.
                Share important family health history|Tell the provider about family history that may be relevant.
                Ask what a test is for|Understanding the reason for a test can help you make an informed choice.
                Ask about benefits and risks|MedlinePlus recommends discussing benefits and risks of tests or treatments.
                Ask what to expect next|Clarify the next step and when you should return.
                Ask when to contact the clinic|Know what changes or symptoms should prompt follow-up.
                Tell the provider what worries you most|Clear communication helps the provider understand your concerns.
                Be honest about habits that affect health|Your provider needs accurate information to offer appropriate care.
                Ask for simpler words when needed|You deserve explanations you can understand.
                Repeat back key instructions|Repeating information can help check that you understood it correctly.
                Take notes during the visit|Written notes can help you remember instructions afterward.
                Ask before leaving if a direction is unclear|The care team can clarify instructions while you are there.
                Bring a trusted support person if helpful|A support person may help you remember questions and answers.
                Tell the provider about recent emergency visits|Recent care can be relevant to your current concern.
                Mention changes in sleep, appetite, or energy|These changes may be useful context for a health assessment.
                Ask whether you are due for screening|MedlinePlus includes screening questions to raise at a visit.
                Ask whether a medicine should be continued|Discuss the question with the prescriber rather than deciding alone.
                Ask about other treatment options|A provider can explain options that may fit your situation.
                Bring relevant health records|Reports or treatment notes can help the care team understand your history.
                Check you know how to follow up|Confirm the clinic contact method and any planned next appointment.
                Ask for an interpreter if needed|Request language support so you can understand and share information clearly.
            """
        )
    )

    private val healthTips2026Catalog = tipTopics.flatMapIndexed { topicIndex, tipTopic ->
        tipTopic.entries.mapIndexed { entryIndex, entry ->
            HealthTip(
                id = "tip_${topicIndex + 1}_${entryIndex + 1}",
                title = entry.title,
                category = tipTopic.category,
                shortSummary = entry.summary,
                keyPoints = emptyList(),
                sourceName = tipTopic.sourceName,
                sourceUrl = tipTopic.sourceUrl,
                reviewedAt = REVIEW_DATE,
                dateKey = ""
            )
        }
    }

    private val healthTips2027Catalog = HealthTips2027Catalog.all2027Tips

    private val healthTipsCatalog = healthTips2026Catalog + healthTips2027Catalog

    init {
        check(healthTips2026Catalog.size == TIP_COUNT) {
            "Expected $TIP_COUNT reviewed health tips for 2026."
        }
        check(healthTips2027Catalog.size == HealthTips2027Catalog.TIP_COUNT_2027) {
            "Expected ${HealthTips2027Catalog.TIP_COUNT_2027} reviewed health tips for 2027."
        }
    }

    val tipCount: Int get() = healthTipsCatalog.size

    fun getTodayTip(todayDateKey: String = currentTodayKey()): HealthTip {
        val date = parseDate(todayDateKey)
        val calendar = Calendar.getInstance().apply { time = date ?: Date() }
        val year = calendar.get(Calendar.YEAR)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR) - 1
        // 2027 gets its own fresh, non-repeating 366-tip set; 2026 keeps the original 366;
        // 2028+ rotates across all 732 tips (149 is coprime with both 366 and 732).
        val activePool = when {
            year == 2027 -> healthTips2027Catalog
            year <= 2026 -> healthTips2026Catalog
            else -> healthTipsCatalog
        }
        val yearOffset = (year * 97) % activePool.size
        val shuffledIndex = (dayOfYear * 149 + yearOffset) % activePool.size
        return activePool[shuffledIndex].copy(dateKey = todayDateKey)
    }

    fun getAllTips(): List<HealthTip> {
        val todayKey = currentTodayKey()
        return healthTipsCatalog.map { it.copy(dateKey = todayKey) }
    }

    private fun parseDate(dateKey: String): Date? = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(dateKey)
    }.getOrNull()

    private fun currentTodayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
