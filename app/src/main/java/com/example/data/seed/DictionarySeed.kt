package com.example.data.seed

import com.example.data.model.WordLookupInfo

object DictionarySeed {
    private data class Entry(
        val meaningAr: String,
        val ipa: String,
        val exampleEn: String,
        val exampleAr: String,
    )

    private val entries: Map<String, Entry> = mapOf(
        "hi" to Entry("مرحباً", "/haɪ/", "Hi, how are you doing?", "مرحباً، كيف حالك؟"),
        "really" to Entry("حقاً / جداً", "/ˈrɪəli/", "It is really helpful.", "إنه مفيد حقاً."),
        "nice" to Entry("لطيف / جميل", "/naɪs/", "What a nice morning!", "يا له من صباح لطيف!"),
        "meet" to Entry("يقابل / يلتقي", "/miːt/", "Nice to meet you.", "سررت بمقابلتك."),
        "today" to Entry("اليوم", "/təˈdeɪ/", "Let's practice today.", "دعنا نتدرب اليوم."),
        "name" to Entry("اسم", "/neɪm/", "My name is Sami.", "اسمي سامي."),
        "learning" to Entry("يتعلم / التعلم", "/ˈlɜːrnɪŋ/", "She is learning quickly.", "هي تتعلم بسرعة."),
        "english" to Entry("اللغة الإنجليزية", "/ˈɪŋɡlɪʃ/", "I speak English every day.", "أتحدث الإنجليزية كل يوم."),
        "every" to Entry("كل", "/ˈɛvri/", "Every step counts.", "كل خطوة مهمة."),
        "day" to Entry("يوم", "/deɪ/", "Have a great day.", "أتمنى لك يوماً رائعاً."),
        "where" to Entry("أين", "/wɛr/", "Where do you live?", "أين تعيش؟"),
        "from" to Entry("من", "/frʌm/", "I am from Jordan.", "أنا من الأردن."),
        "long" to Entry("طويل / مدة", "/lɔːŋ/", "How long does it take?", "كم يستغرق من الوقت؟"),
        "lived" to Entry("عاش", "/lɪvd/", "They lived here for years.", "عاشوا هنا لسنوات."),
        "here" to Entry("هنا", "/hɪr/", "Please wait here.", "انتظر هنا من فضلك."),
        "could" to Entry("هل يمكن", "/kʊd/", "Could you repeat that?", "هل يمكنك إعادة ذلك؟"),
        "please" to Entry("من فضلك", "/pliːz/", "One coffee, please.", "قهوة واحدة من فضلك."),
        "speak" to Entry("يتحدث", "/spiːk/", "Speak clearly and slowly.", "تحدث بوضوح وببطء."),
        "little" to Entry("قليل", "/ˈlɪtəl/", "Just a little bit.", "القليل فقط."),
        "more" to Entry("أكثر", "/mɔːr/", "Tell me more about it.", "أخبرني المزيد عنه."),
        "slowly" to Entry("ببطء", "/ˈsloʊli/", "Read the sentence slowly.", "اقرأ الجملة ببطء."),
        "thank" to Entry("يشكر", "/θæŋk/", "Thank you for helping.", "شكراً لمساعدتك."),
        "much" to Entry("كثيراً", "/mʌtʃ/", "Thank you so much.", "شكراً جزيلاً لك."),
        "around" to Entry("حول / بالجوار", "/əˈraʊnd/", "See you around.", "أراك بالجوار قريباً."),
        "soon" to Entry("قريباً", "/suːn/", "I will call you soon.", "سأتصل بك قريباً."),
        "small" to Entry("صغير", "/smɔːl/", "We live in a small town.", "نعيش في بلدة صغيرة."),
        "family" to Entry("عائلة / أسرة", "/ˈfæməli/", "My family loves traveling.", "عائلتي تحب السفر."),
        "very" to Entry("جداً", "/ˈvɛri/", "She is very kind.", "هي لطيفة جداً."),
        "close" to Entry("قريب / مترابط", "/kloʊs/", "We are very close friends.", "نحن أصدقاء مقربون جداً."),
        "older" to Entry("أكبر سناً", "/ˈoʊldər/", "My older sister studies law.", "أختي الكبرى تدرس القانون."),
        "brother" to Entry("أخ", "/ˈbrʌðər/", "My brother enjoys reading.", "أخي يستمتع بالقراءة."),
        "works" to Entry("يعمل", "/wɜːrks/", "He works remotely.", "يعمل عن بُعد."),
        "engineer" to Entry("مهندس", "/ˌɛndʒɪˈnɪr/", "She is a software engineer.", "هي مهندسة برمجيات."),
        "usually" to Entry("عادةً", "/ˈjuːʒuəli/", "I usually wake up early.", "أستيقظ مبكراً عادةً."),
        "dinner" to Entry("عشاء", "/ˈdɪnər/", "Dinner is ready now.", "العشاء جاهز الآن."),
        "together" to Entry("معاً", "/təˈɡɛðər/", "Let's study together.", "دعنا ندرس معاً."),
        "friday" to Entry("الجمعة", "/ˈfraɪdeɪ/", "Friday is my rest day.", "الجمعة يوم راحتي."),
        "nights" to Entry("ليالٍ / أمسيات", "/naɪts/", "Quiet nights help me focus.", "الليالي الهادئة تساعدني على التركيز."),
        "best" to Entry("الأفضل", "/bɛst/", "Do your best every day.", "ابذل قصارى جهدك كل يوم."),
        "friend" to Entry("صديق", "/frɛnd/", "A good friend listens.", "الصديق الجيد ينصت."),
        "because" to Entry("لأن", "/bɪˈkɔːz/", "I smiled because it worked.", "ابتسمت لأن الأمر نجح."),
        "always" to Entry("دائماً", "/ˈɔːlweɪz/", "She always arrives on time.", "هي تصل في الموعد دائماً."),
        "listens" to Entry("يستمع", "/ˈlɪsənz/", "He listens carefully.", "إنه يستمع بعناية."),
        "wait" to Entry("ينتظر", "/weɪt/", "I can't wait to start.", "لا أستطيع الانتظار للبدء."),
        "introduce" to Entry("يقدّم / يعرّف", "/ˌɪntrəˈduːs/", "Let me introduce myself.", "دعني أعرّفك بنفسي."),
        "parents" to Entry("الوالدان", "/ˈpɛrənts/", "My parents are proud.", "والداي فخوران."),
        "cup" to Entry("كوب", "/kʌp/", "A cup of warm tea.", "كوب من الشاي الدافئ."),
        "coffee" to Entry("قهوة", "/ˈkɔːfi/", "I love fresh coffee.", "أحب القهوة الطازجة."),
        "milk" to Entry("حليب", "/mɪlk/", "Add a splash of milk.", "أضف قليلاً من الحليب."),
        "menu" to Entry("قائمة الطعام", "/ˈmɛnjuː/", "May I see the menu?", "هل يمكنني رؤية القائمة؟"),
        "water" to Entry("ماء", "/ˈwɔːtər/", "Drink plenty of water.", "اشرب الكثير من الماء."),
        "still" to Entry("هادئ / غير غازي", "/stɪl/", "Still water, please.", "ماء عادي من فضلك."),
        "first" to Entry("أولاً", "/fɜːrst/", "Listen first, then speak.", "استمع أولاً ثم تحدث."),
        "meal" to Entry("وجبة", "/miːl/", "Enjoy your meal!", "بالهناء والشفاء!"),
        "tastes" to Entry("مذاقه", "/teɪsts/", "This soup tastes amazing.", "هذا الحساء مذاقه رائع."),
        "delicious" to Entry("لذيذ", "/dɪˈlɪʃəs/", "The bread is delicious.", "الخبز لذيذ."),
        "freshly" to Entry("بشكل طازج", "/ˈfrɛʃli/", "Freshly brewed coffee.", "قهوة محضرة طازجة."),
        "made" to Entry("مصنوع / مُعدّ", "/meɪd/", "It is made by hand.", "إنها مصنوعة يدوياً."),
        "excuse" to Entry("معذرة", "/ɪkˈskjuːz/", "Excuse me, can you help?", "معذرة، هل يمكنك المساعدة؟"),
        "dish" to Entry("طبق", "/dɪʃ/", "What is your favorite dish?", "ما طبقك المفضل؟"),
        "contain" to Entry("يحتوي على", "/kənˈteɪn/", "Does it contain sugar?", "هل يحتوي على سكر؟"),
        "nuts" to Entry("مكسرات", "/nʌts/", "I am allergic to nuts.", "لدي حساسية من المكسرات."),
        "bill" to Entry("فاتورة", "/bɪl/", "Could we have the bill?", "هل يمكننا الحصول على الفاتورة؟"),
        "whenever" to Entry("متى ما", "/wɛnˈɛvər/", "Call me whenever you can.", "اتصل بي متى استطعت."),
        "ready" to Entry("جاهز", "/ˈrɛdi/", "Are you ready to record?", "هل أنت جاهز للتسجيل؟"),
        "gate" to Entry("بوابة", "/ɡeɪt/", "Boarding starts at gate five.", "يبدأ الصعود من البوابة خمسة."),
        "morning" to Entry("صباح", "/ˈmɔːrnɪŋ/", "Good morning everyone.", "صباح الخير جميعاً."),
        "flight" to Entry("رحلة جوية", "/flaɪt/", "Our flight was smooth.", "كانت رحلتنا مريحة."),
        "leave" to Entry("يغادر", "/liːv/", "We leave at eight.", "نغادر الساعة الثامنة."),
        "window" to Entry("نافذة", "/ˈwɪndoʊ/", "I prefer a window seat.", "أفضل مقعداً بجانب النافذة."),
        "seat" to Entry("مقعد", "/siːt/", "This seat is taken.", "هذا المقعد محجوز."),
        "available" to Entry("متاح", "/əˈveɪləbəl/", "Is it available now?", "هل هو متاح الآن؟"),
        "downtown" to Entry("وسط المدينة", "/ˈdaʊntaʊn/", "Let's meet downtown.", "دعنا نلتقي في وسط المدينة."),
        "train" to Entry("قطار", "/treɪn/", "The train arrived early.", "وصل القطار مبكراً."),
        "missed" to Entry("فاته", "/mɪst/", "I almost missed the train.", "كدت أن يفوتني القطار."),
        "bus" to Entry("حافلة", "/bʌs/", "The bus stops here.", "الحافلة تتوقف هنا."),
        "traffic" to Entry("حركة المرور", "/ˈtræfɪk/", "Traffic is light today.", "حركة المرور خفيفة اليوم."),
        "heavy" to Entry("كثيف / ثقيل", "/ˈhɛvi/", "Heavy rain slowed us down.", "أبطأنا المطر الغزير."),
        "point" to Entry("يشير / يوجّه", "/pɔɪnt/", "Point me to the exit.", "دلّني على المخرج."),
        "nearest" to Entry("الأقرب", "/ˈnɪrɪst/", "Where is the nearest café?", "أين أقرب مقهى؟"),
        "subway" to Entry("مترو الأنفاق", "/ˈsʌbweɪ/", "Take the subway line two.", "استقل خط المترو الثاني."),
        "station" to Entry("محطة", "/ˈsteɪʃən/", "The station is nearby.", "المحطة قريبة من هنا."),
        "jacket" to Entry("سترة", "/ˈdʒækɪt/", "Bring a warm jacket.", "أحضر سترة دافئة."),
        "medium" to Entry("متوسط", "/ˈmiːdiəm/", "I wear a medium.", "أرتدي مقاس متوسط."),
        "size" to Entry("مقاس / حجم", "/saɪz/", "What size do you need?", "ما المقاس الذي تحتاجه؟"),
        "fitting" to Entry("قياس الملابس", "/ˈfɪtɪŋ/", "Try it in the fitting room.", "جربه في غرفة القياس."),
        "located" to Entry("يقع في", "/loʊˈkeɪtɪd/", "The shop is located downtown.", "المتجر يقع في وسط المدينة."),
        "budget" to Entry("ميزانية", "/ˈbʌdʒɪt/", "Stay within your budget.", "التزم بميزانيتك."),
        "cheaper" to Entry("أرخص", "/ˈtʃiːpər/", "Is there a cheaper option?", "هل هناك خيار أرخص؟"),
        "option" to Entry("خيار", "/ˈɑːpʃən/", "That's a smart option.", "هذا خيار ذكي."),
        "instead" to Entry("بدلاً من", "/ɪnˈstɛd/", "Let's walk instead of driving.", "لنمشي بدلاً من القيادة."),
        "cash" to Entry("نقداً", "/kæʃ/", "Do you accept cash?", "هل تقبلون الدفع نقداً؟"),
        "card" to Entry("بطاقة", "/kɑːrd/", "I'll pay by card.", "سأدفع بالبطاقة."),
        "return" to Entry("يعيد / يرجع", "/rɪˈtɜːrn/", "You can return it anytime.", "يمكنك إرجاعها في أي وقت."),
        "receipt" to Entry("إيصال", "/rɪˈsiːt/", "Keep the receipt safely.", "احتفظ بالإيصال بأمان."),
        "mild" to Entry("خفيف", "/maɪld/", "The weather is mild today.", "الطقس معتدل اليوم."),
        "headache" to Entry("صداع", "/ˈhɛdeɪk/", "I have a slight headache.", "لدي صداع طفيف."),
        "early" to Entry("مبكراً", "/ˈɜːrli/", "He arrived early.", "وصل مبكراً."),
        "often" to Entry("غالباً / كم مرة", "/ˈɔːfən/", "How often do you practice?", "كم مرة تتدرب؟"),
        "medicine" to Entry("دواء", "/ˈmɛdɪsɪn/", "Take your medicine on time.", "تناول دواءك في الموعد."),
        "after" to Entry("بعد", "/ˈæftər/", "Rest after lunch.", "استرح بعد الغداء."),
        "enough" to Entry("كافٍ", "/ɪˈnʌf/", "Get enough sleep tonight.", "احصل على نوم كافٍ الليلة."),
        "rest" to Entry("راحة", "/rɛst/", "You need some rest.", "تحتاج إلى بعض الراحة."),
        "helps" to Entry("يساعد", "/hɛlps/", "Reading aloud helps a lot.", "القراءة بصوت عالٍ تساعد كثيراً."),
        "appointment" to Entry("موعد", "/əˈpɔɪntmənt/", "I booked an appointment.", "لقد حجزت موعداً."),
        "tomorrow" to Entry("غداً", "/təˈmɑːroʊ/", "See you tomorrow morning.", "أراك صباح الغد."),
        "afternoon" to Entry("بعد الظهر", "/ˌæftərˈnuːn/", "This afternoon is free.", "بعد ظهر اليوم متاح."),
        "better" to Entry("أفضل", "/ˈbɛtər/", "Practice makes you better.", "التدريب يجعلك أفضل."),
        "yesterday" to Entry("أمس", "/ˈjɛstərdeɪ/", "Yesterday was productive.", "كان يوم أمس مثمراً."),
        "running" to Entry("يمضي / متأخر", "/ˈrʌnɪŋ/", "We are running out of time.", "الوقت ينفد منا."),
        "late" to Entry("متأخر", "/leɪt/", "Sorry for being late.", "آسف على التأخر."),
        "almost" to Entry("تقريباً / أوشك", "/ˈɔːlmoʊst/", "We are almost done.", "لقد أوشكنا على الانتهاء."),
        "catch" to Entry("يلحق / يلتقي", "/kætʃ/", "Let's catch up soon.", "دعنا نلتقي قريباً."),
        "honest" to Entry("صادق / صريح", "/ˈɑːnɪst/", "To be honest, it feels great.", "بصراحة، الشعور رائع."),
        "expect" to Entry("يتوقع", "/ɪkˈspɛkt/", "I didn't expect that.", "لم أتوقع ذلك."),
        "weather" to Entry("طقس", "/ˈwɛðər/", "The weather looks sunny.", "الطقس يبدو مشمساً."),
        "change" to Entry("يتغير / تغيير", "/tʃeɪndʒ/", "Small habits create change.", "العادات الصغيرة تصنع تغييراً."),
        "mind" to Entry("يمانع", "/maɪnd/", "Do you mind waiting?", "هل تمانع الانتظار؟"),
        "volume" to Entry("مستوى الصوت", "/ˈvɑːljuːm/", "Lower the volume please.", "اخفض الصوت من فضلك."),
        "actually" to Entry("في الواقع", "/ˈæktʃuəli/", "I actually enjoy shadowing.", "أنا أستمتع فعلاً بالتظليل."),
        "common" to Entry("مشترك / شائع", "/ˈkɑːmən/", "We share a common goal.", "نتشارك هدفاً واحداً."),
        "focusing" to Entry("يركّز", "/ˈfoʊkəsɪŋ/", "I'm focusing on intonation.", "أركز على التجويد."),
        "improving" to Entry("يحسّن", "/ɪmˈpruːvɪŋ/", "Your fluency is improving.", "طلاقتك تتحسن."),
        "skills" to Entry("مهارات", "/skɪlz/", "Speaking skills grow daily.", "مهارات التحدث تنمو يومياً."),
        "deadline" to Entry("الموعد النهائي", "/ˈdɛdlaɪn/", "The deadline is Friday.", "الموعد النهائي هو الجمعة."),
        "tasks" to Entry("مهام", "/tæsks/", "List your main tasks.", "اكتب مهامك الرئيسية."),
        "manageable" to Entry("سهل الإدارة", "/ˈmænɪdʒəbəl/", "Keep goals manageable.", "اجعل الأهداف قابلة للتحقيق."),
        "steps" to Entry("خطوات", "/stɛps/", "Follow these simple steps.", "اتبع هذه الخطوات البسيطة."),
        "report" to Entry("تقرير", "/rɪˈpɔːrt/", "Send the report today.", "أرسل التقرير اليوم."),
        "unclear" to Entry("غير واضح", "/ʌnˈklɪr/", "Ask if anything is unclear.", "اسأل إذا كان هناك أي غموض."),
        "practicing" to Entry("التدرب", "/ˈpræktɪsɪŋ/", "Keep practicing daily.", "استمر بالتدرب يومياً."),
        "difference" to Entry("فرق", "/ˈdɪfrəns/", "Focus makes a difference.", "التركيز يصنع فرقاً."),
        "wrap" to Entry("يختتم / يلف", "/ræp/", "Let's wrap up the call.", "دعونا نختتم المكالمة."),
        "review" to Entry("يراجع", "/rɪˈvjuː/", "Review your saved words.", "راجع كلماتك المحفوظة."),
        "priorities" to Entry("أولويات", "/praɪˈɔːrətiz/", "Focus on your priorities.", "ركز على أولوياتك."),
        "appreciate" to Entry("يقدّر", "/əˈpriːʃieɪt/", "I appreciate your effort.", "أقدّر مجهودك."),
        "feedback" to Entry("ملاحظات / تغذية راجعة", "/ˈfiːdbæk/", "Feedback helps us grow.", "الملاحظات تساعدنا على التطور."),
        "address" to Entry("يعالج / يتعامل مع", "/əˈdrɛs/", "We will address the issue.", "سنعالج المشكلة."),
        "update" to Entry("تحديث", "/ˈʌpdeɪt/", "Here is a quick update.", "إليك تحديثاً سريعاً."),
        "practical" to Entry("عملي", "/ˈpræktɪkəl/", "Give a practical example.", "أعطِ مثالاً عملياً."),
        "standpoint" to Entry("وجهة نظر / منظور", "/ˈstændpɔɪnt/", "From a user standpoint.", "من منظور المستخدم."),
        "rollout" to Entry("إطلاق تدريجي", "/ˈroʊlaʊt/", "The rollout went smoothly.", "تم الإطلاق بسلاسة."),
        "reduces" to Entry("يقلل", "/rɪˈduːsɪz/", "Preparation reduces stress.", "التحضير يقلل التوتر."),
        "feasible" to Entry("ممكن عملياً", "/ˈfiːzəbəl/", "Is this timeline feasible?", "هل هذا الجدول الزمني ممكن؟"),
        "concise" to Entry("موجز / مختصر", "/kənˈsaɪs/", "Keep your message concise.", "اجعل رسالتك موجزة."),
        "summary" to Entry("ملخص", "/ˈsʌməri/", "Read the brief summary.", "اقرأ الملخص الموجز."),
        "align" to Entry("يتوافق / ينسّق", "/əˈlaɪn/", "Let's align on the plan.", "دعنا نتفق على الخطة."),
        "findings" to Entry("نتائج البحث", "/ˈfaɪndɪŋz/", "The findings are clear.", "النتائج واضحة."),
        "suggest" to Entry("يشير إلى / يقترح", "/səˈdʒɛst/", "Results suggest steady growth.", "تشير النتائج إلى نمو مستمر."),
        "compelling" to Entry("مقنع / لافت", "/kəmˈpɛlɪŋ/", "That's a compelling point.", "هذه نقطة مقنعة."),
        "correlation" to Entry("ارتباط إحصائي", "/ˌkɔːrəˈleɪʃən/", "Study the correlation.", "ادرس الارتباط بين المتغيرات."),
        "causation" to Entry("علاقة سببية", "/kɔːˈzeɪʃən/", "Prove causation carefully.", "أثبت العلاقة السببية بعناية."),
        "unverified" to Entry("غير مؤكد", "/ˌʌnˈvɛrɪfaɪd/", "Avoid unverified claims.", "تجنب الادعاءات غير المؤكدة."),
        "evaluating" to Entry("تقييم", "/ɪˈvæljueɪtɪŋ/", "Evaluating options takes care.", "تقييم الخيارات يتطلب عناية."),
        "conflicting" to Entry("متعارض", "/kənˈflɪktɪŋ/", "Compare conflicting views.", "قارن الآراء المتعارضة."),
        "theories" to Entry("نظريات", "/ˈθɪəriz/", "Two theories explain this.", "نظريتان تفسران ذلك."),
        "context" to Entry("سياق", "/ˈkɑːntɛkst/", "Words depend on context.", "الكلمات تعتمد على السياق."),
        "crucial" to Entry("جوهري / حاسم", "/ˈkruːʃəl/", "Rhythm is crucial in speech.", "الإيقاع جوهري في الكلام."),
        "empirical" to Entry("تجريبي", "/ɪmˈpɪrɪkəl/", "Support it with empirical proof.", "ادعمه بدليل تجريبي."),
        "evidence" to Entry("دليل / برهان", "/ˈɛvɪdəns/", "The evidence is strong.", "الدليل قوي."),
        "hypothesis" to Entry("فرضية", "/haɪˈpɑːθəsɪs/", "Test your hypothesis.", "اختبر فرضيتك."),
        "promise" to Entry("واعد / أمل", "/ˈprɑːmɪs/", "The idea shows promise.", "الفكرة تبدو واعدة."),
        "subtle" to Entry("دقيق / خفي", "/ˈsʌtəl/", "Notice the subtle difference.", "لاحظ الفرق الدقيق."),
        "nuances" to Entry("فروق دقيقة", "/ˈnuːɑːnsɪz/", "Learn the nuances of tone.", "تعلّم الفروق الدقيقة في النبرة."),
        "fostering" to Entry("تعزيز / تنمية", "/ˈfɔːstərɪŋ/", "Fostering confidence takes time.", "تعزيز الثقة يحتاج وقتاً."),
        "recall" to Entry("استرجاع", "/rɪˈkɔːl/", "Active recall builds memory.", "الاسترجاع النشط يقوي الذاكرة."),
        "dramatically" to Entry("بشكل ملحوظ", "/drəˈmætɪkli/", "Practice improves speed dramatically.", "التدريب يحسّن السرعة بشكل ملحوظ."),
        "retention" to Entry("الاحتفاظ بالمعلومة", "/rɪˈtɛnʃən/", "Shadowing boosts retention.", "التظليل يعزز الاحتفاظ بالمفردات."),
        "ultimately" to Entry("في نهاية المطاف", "/ˈʌltɪmətli/", "Ultimately, consistency wins.", "في النهاية، الاستمرارية هي ما ينجح."),
        "bridging" to Entry("الربط بين", "/ˈbrɪdʒɪŋ/", "Bridging theory and practice.", "الربط بين النظرية والتطبيق."),
        "insight" to Entry("بصيرة / فهم عميق", "/ˈɪnsaɪt/", "She shared useful insight.", "شاركت فهماً مفيداً."),
        "application" to Entry("تطبيق عملي", "/ˌæplɪˈkeɪʃən/", "Daily application matters.", "التطبيق اليومي مهم."),
        "innovation" to Entry("ابتكار", "/ˌɪnəˈveɪʃən/", "Curiosity drives innovation.", "الفضول يقود الابتكار."),
        "meaningful" to Entry("هادف / ذو معنى", "/ˈmiːnɪŋfəl/", "Make every session meaningful.", "اجعل كل جلسة ذات معنى."),
    )

    fun normalize(raw: String): String =
        raw.lowercase()
            .replace(Regex("^[^a-z0-9']+|[^a-z0-9']+$"), "")
            .trim()

    fun estimateSyllables(word: String): String {
        val clean = normalize(word).replace("'", "")
        if (clean.length <= 3) return clean
        val vowels = setOf('a', 'e', 'i', 'o', 'u', 'y')
        val chunks = mutableListOf<String>()
        var current = StringBuilder()
        var prevVowel = false
        for (i in clean.indices) {
            val ch = clean[i]
            val isVowel = ch in vowels
            current.append(ch)
            if (!isVowel && prevVowel && i < clean.length - 1 && clean.substring(i + 1).any { it in vowels }) {
                chunks.add(current.toString())
                current = StringBuilder()
            }
            prevVowel = isVowel
        }
        if (current.isNotEmpty()) {
            if (chunks.isNotEmpty() && current.length == 1 && !current.any { it in vowels }) {
                chunks[chunks.lastIndex] = chunks.last() + current.toString()
            } else {
                chunks.add(current.toString())
            }
        }
        return chunks.joinToString(" - ")
    }

    fun lookup(rawWord: String, contextSentence: String = ""): WordLookupInfo {
        val cleanDisplay = rawWord.replace(Regex("^[^A-Za-z0-9']+|[^A-Za-z0-9']+$"), "")
        val normalized = normalize(rawWord)
        val entry = entries[normalized]
            ?: entries[normalized.substringBefore("'")]
            ?: entries[normalized.removeSuffix("s")]
            ?: entries[normalized.removeSuffix("ed")]
            ?: entries[normalized.removeSuffix("ing")]

        return if (entry != null) {
            WordLookupInfo(
                word = cleanDisplay.ifEmpty { rawWord },
                normalizedWord = normalized,
                meaningAr = entry.meaningAr,
                ipa = entry.ipa,
                exampleEn = entry.exampleEn,
                exampleAr = entry.exampleAr,
                syllableHint = estimateSyllables(cleanDisplay),
                isInDictionary = true,
            )
        } else {
            WordLookupInfo(
                word = cleanDisplay.ifEmpty { rawWord },
                normalizedWord = normalized,
                meaningAr = "",
                ipa = "/$normalized/",
                exampleEn = contextSentence.ifBlank { cleanDisplay },
                exampleAr = "أضف ترجمة أو ملاحظة خاصة بك لهذه الكلمة قبل حفظها.",
                syllableHint = estimateSyllables(cleanDisplay),
                isInDictionary = false,
            )
        }
    }
}
