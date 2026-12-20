package com.example.data

import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.Semester
import com.example.model.Subject
import kotlin.random.Random

object QuestionBank {

    /**
     * Complete Science (العلوم - ثالث متوسط - اختبار نافس) question bank extracted
     * directly from the user-provided PDF (5 Models: الأول إلى الخامس).
     * Diagram-dependent questions were skipped or converted to self-contained text.
     */
    private val nafsScienceQuestions: List<Question> = listOf(
        // ==================== النموذج الأول (FIRST) ====================
        Question("n1_01", Subject.SCIENCE, Semester.FIRST, "ماذا تسمى الصخور المنصهرة التي تتدفق على سطح الأرض؟", listOf("الحمم", "اللابة", "الصدع", "التحلل"), 1, 0),
        Question("n1_02", Subject.SCIENCE, Semester.FIRST, "تغير شكل المثلجات عند العودة للمنزل وبقيت النكهة كما هي، ما السبب؟", listOf("ارتفاع درجة الحرارة", "تغير لونها", "تأثرها بشكل الإناء", "انخفاض درجة الحرارة"), 0, 2),
        Question("n1_03", Subject.SCIENCE, Semester.FIRST, "ما المخلوط غير المتجانس مما يلي؟", listOf("الأسيتون في الماء", "السكر في الماء", "الزيت والخل الممزوجان تماماً", "الطباشير في الماء"), 3, 2),
        Question("n1_04", Subject.SCIENCE, Semester.FIRST, "ما الجسيمات التي توجد داخل نواة الذرة؟", listOf("الإلكترونات", "البروتونات فقط", "النيوترونات فقط", "البروتون والنيوترون"), 3, 1),
        Question("n1_05", Subject.SCIENCE, Semester.FIRST, "أيّ الأمراض التالية يسببها فيروس؟", listOf("القرحة", "الملاريا", "السُل", "الأنفلونزا"), 3, 2),
        Question("n1_06", Subject.SCIENCE, Semester.FIRST, "أيّ أعضاء الجهاز البولي يجتمع فيها البول؟", listOf("الكلية", "الحالب", "المثانة", "الإحليل"), 2, 0),
        Question("n1_07", Subject.SCIENCE, Semester.FIRST, "لماذا يعد القطن من الموارد الطبيعية المتجددة؟", listOf("ينمو بكميات كبيرة", "يُحصد كل عام", "يمكن الحصول عليه صناعياً", "لا يحتاج لضوء الشمس لينمو"), 1, 0),
        Question("n1_08", Subject.SCIENCE, Semester.FIRST, "أيّ التحولات يحدث في محرك السيارة عندما تبدأ بالحركة؟", listOf("كيميائية ← حرارية", "كيميائية ← ميكانيكية", "كيميائية ← ضوئية", "كيميائية ← صوتية"), 1, 0),
        Question("n1_09", Subject.SCIENCE, Semester.FIRST, "سلّط خالد كشافاً ضوئياً على منشور زجاجي، ما اللون الذي ينحرف بشكل أكبر؟", listOf("الأحمر لطول موجته الكبير", "الأزرق لطول موجته الكبير", "الأحمر لطول موجته الصغير", "الأزرق لطول موجته الصغير"), 3, 1),
        Question("n1_10", Subject.SCIENCE, Semester.FIRST, "عند سقوط حجر على الأرض، فإن الأرض والحجر يجذب كل منهما الآخر، ما التفسير؟", listOf("لكل فعل رد فعل مساوٍ في المقدار ومعاكس في الاتجاه", "لكل فعل رد فعل مساوٍ في المقدار والاتجاه", "محصلة القوى المؤثرة تساوي صفر", "إحدى القوى المؤثرة تساوي صفر"), 0, 1),
        Question("n1_11", Subject.SCIENCE, Semester.FIRST, "على ماذا نحصل عند مزج الملح في الماء؟", listOf("عنصر", "مركب", "جزيء", "محلول"), 3, 1),
        Question("n1_12", Subject.SCIENCE, Semester.FIRST, "أي من نسب العناصر التالية تمثل مركب هيدروكسيد الصوديوم NaOH؟", listOf("1 : 1", "2 : 1", "1 : 2 : 1", "1 : 1 : 1"), 3, 2),
        Question("n1_13", Subject.SCIENCE, Semester.FIRST, "على ماذا يدل وجود حيوانات مختلفة في بيئة واحدة من بيئات المملكة؟", listOf("تنوع النظام البيئي", "تنوع وراثي", "تنوع جيني", "تنوع نوعي"), 0, 3),
        Question("n1_14", Subject.SCIENCE, Semester.FIRST, "لوحظ أن بعض أنواع الطيور تنقرض، أيّاً مما يلي سبب جوهري لانقراضها؟", listOf("تدمير الموطن البيئي", "تفاوت درجات الحرارة", "الرياح الموسمية", "هطول الأمطار"), 0, 1),
        Question("n1_15", Subject.SCIENCE, Semester.FIRST, "ما الجزء المسؤول عن امتصاص الماء والأملاح المعدنية في جذور النباتات؟", listOf("الكامبيوم", "الشعيرات الجذرية", "اللحاء", "الثغور"), 1, 2),
        Question("n1_16", Subject.SCIENCE, Semester.FIRST, "تقوم النباتات بعملية البناء الضوئي، فما المادة التي تنتج عن هذه العملية؟", listOf("CO2", "O2", "H2O", "CO"), 1, 2),
        Question("n1_17", Subject.SCIENCE, Semester.FIRST, "فسر: يطلق على كوكب الزهرة نجم الصباح؟", listOf("انعكاس أشعة الشمس بسبب كثافة غلافه الجوي", "انكسار أشعة الشمس بسبب كثافة غلافه الجوي", "بسبب حجمه الكبير", "بسبب ارتفاع درجة حرارة سطحه"), 0, 1),
        Question("n1_18", Subject.SCIENCE, Semester.FIRST, "لدى فيصل دائرة كهربائية لم تكتمل، ما المادة التي تغلق دائرته؟", listOf("ملعقة خشبية", "ساق زجاجية", "قطعة نحاس", "مسطرة بلاستيكية"), 2, 0),
        Question("n1_24", Subject.SCIENCE, Semester.FIRST, "أي من التفاعلات التالية لا يعد مثالاً على تفاعل طارد للحرارة؟", listOf("تفكك الماء إلى H و O", "انفجار الألعاب النارية", "إشعاع بعض الأسماك للضوء", "احتراق البروبان"), 0, 2),
        Question("n1_25", Subject.SCIENCE, Semester.FIRST, "حينما يؤدي أحمد التمارين الرياضية، ما تحولات الطاقة في جسمه؟", listOf("كيميائية ← ضوئية", "ضوئية ← كامنة", "كيميائية ← حركية", "ضوئية ← حرارية"), 2, 1),
        Question("n1_26", Subject.SCIENCE, Semester.FIRST, "ماذا يحدث لحجم جماعة الطيور إذا تناقص عدد أشجار الغابة؟", listOf("تتناقص", "تزداد", "تتكاثر", "لا تتأثر"), 0, 3),
        Question("n1_27", Subject.SCIENCE, Semester.FIRST, "تساعد العصارة الصفراوية على هضم الدهون؛ أي طعام يمتنع عنه من أُزيلت حويصلته الصفراوية؟", listOf("الفاكهة", "الحبوب", "الجبن", "الخضروات"), 2, 1),
        Question("n1_28", Subject.SCIENCE, Semester.FIRST, "ما العامل الذي يساهم في عوم الأسماك في المياه؟", listOf("شكل السمكة", "سوائل الجسم", "الغازات", "حجم السمكة"), 2, 0),
        Question("n1_29", Subject.SCIENCE, Semester.FIRST, "ما التأثير المتوقع على الحشائش عند قطع بعض أشجار الغابات؟", listOf("تذبل وتموت", "يزداد معدل تنفسها", "يزداد نموها", "لا يحدث شيء"), 2, 1),
        Question("n1_30", Subject.SCIENCE, Semester.FIRST, "تفرز المعدة مادة حمضية هاضمة، ما السبب الذي يجعلها لا تهضم نفسها؟", listOf("محمية بطبقة من الأهداب", "محمية بطبقة من الخملات", "محمية بطبقة من المخاط", "وجود الغذاء"), 2, 1),

        // ==================== النموذج الثاني (SECOND) ====================
        Question("n2_01", Subject.SCIENCE, Semester.SECOND, "ما هو التسونامي؟", listOf("الموجات الزلزالية المائية", "البراكين", "قوة الزلزال", "صخور منصهرة"), 0, 2),
        Question("n2_02", Subject.SCIENCE, Semester.SECOND, "وجود قطرات ماء على زجاج السيارة صباحاً، ما سبب ذلك؟", listOf("التكثف", "التبخر", "الغليان", "التسامي"), 0, 1),
        Question("n2_03", Subject.SCIENCE, Semester.SECOND, "أيّ من الأمثلة التالية يعد محلولاً مكوناً من سائل في سائل؟", listOf("ثاني أكسيد الكربون في الماء", "ملح الطعام في الماء", "الأسيتون في الماء", "بخار الماء في الهواء"), 2, 1),
        Question("n2_04", Subject.SCIENCE, Semester.SECOND, "إذا كان عدد البروتونات في ذرة الكلور 17 بروتوناً، فما العدد الذري له؟", listOf("35", "17", "14", "7"), 1, 2),
        Question("n2_05", Subject.SCIENCE, Semester.SECOND, "ما هو خط الدفاع الأول في جسم الإنسان؟", listOf("الجلد", "خلايا الدم الحمراء", "الأنزيمات", "الهرمونات"), 0, 1),
        Question("n2_06", Subject.SCIENCE, Semester.SECOND, "أين يُصنع فيتامين د في جسم الإنسان؟", listOf("العظام", "الأمعاء", "الجلد", "العضلات"), 2, 0),
        Question("n2_07", Subject.SCIENCE, Semester.SECOND, "عند دخولك ببيت زجاجي تشعر بتأثير يشبه ظاهرة تسمى:", listOf("الأمطار الحمضية", "الاحتباس الحراري", "استنزاف طبقة الأوزون", "الضباب الدخاني"), 1, 3),
        Question("n2_10", Subject.SCIENCE, Semester.SECOND, "لاعب الجمباز يدفع جهاز المتوازي بقوة لأسفل، ما قوة رد فعل الجهاز في اللاعب؟", listOf("مساوية في المقدار إلى أسفل", "مساوية في المقدار إلى أعلى", "أكبر مقداراً في نفس الاتجاه", "أقل مقداراً ومعاكسة في الاتجاه"), 1, 3),
        Question("n2_11", Subject.SCIENCE, Semester.SECOND, "ما نوع المادة المتكونة من تفاعل غاز الكلور مع فلز الصوديوم؟", listOf("عنصر", "مركب", "مخلوط", "محلول"), 1, 2),
        Question("n2_12", Subject.SCIENCE, Semester.SECOND, "أيّ من نسب العناصر تمثل مركب حمض الكبريتيك H2SO4 (هيدروجين:كبريت:أكسجين)؟", listOf("2 : 1 : 4", "2 : 4 : 1", "1 : 2 : 4", "4 : 2 : 1"), 0, 1),
        Question("n2_13", Subject.SCIENCE, Semester.SECOND, "أي مما يلي يمثل تزاوجاً ينتج فقط نباتات طويلة (السائد T)؟", listOf("TT × tt", "Tt × Tt", "Tt × tt", "tt × tt"), 0, 1),
        Question("n2_15", Subject.SCIENCE, Semester.SECOND, "بماذا تمتاز التوائم المتماثلة؟", listOf("تنشأ من بويضة واحدة", "تنشأ من عدة بويضات", "لها مادة وراثية مختلفة", "تختلف في نوع الجنس"), 0, 1),
        Question("n2_16", Subject.SCIENCE, Semester.SECOND, "مما يميز النبات وجود بلاستيدات خضراء، ما العملية الحيوية التي تقوم بها؟", listOf("التنفس الخلوي", "التخمر", "البناء الضوئي", "النقل النشط"), 2, 0),
        Question("n2_17", Subject.SCIENCE, Semester.SECOND, "يصل ضوء الشمس للأرض في 8 دقائق والقمر في 15 ثانية تقريباً، ما السبب؟", listOf("الشمس أبعد عن الأرض من القمر", "الشمس المصدر الأساسي للضوء", "القمر أقرب للشمس", "الشمس أقرب للأرض من القمر"), 0, 1),
        Question("n2_18", Subject.SCIENCE, Semester.SECOND, "أي مادة يصعب انتقال الشحنات الكهربائية خلالها؟", listOf("حديد", "نحاس", "بلاستيك", "ذهب"), 2, 1),
        Question("n2_19", Subject.SCIENCE, Semester.SECOND, "إذا كانت المقاومة الكهربائية ثابتة وتضاعف التيار 3 مرات، ماذا يحدث للجهد؟", listOf("يقل إلى النصف", "لا يتغير", "يتضاعف ثلاث مرات", "يقل إلى الثلث"), 2, 1),
        Question("n2_21", Subject.SCIENCE, Semester.SECOND, "أي مما يلي يفسر سبب أن الغاز يملأ أي وعاء يوضع فيه؟", listOf("جسيماته تهتز في موضعها", "قوى التجاذب قوية", "الجسيمات مرتبة بانتظام", "المسافة بين الجسيمات كبيرة فتصبح حرة"), 3, 0),
        Question("n2_22", Subject.SCIENCE, Semester.SECOND, "أي مما يلي مثال للتحول الفيزيائي؟", listOf("عود الكبريت المشتعل", "النباتات المتعفنة", "الفضة المتأكسدة", "الثلج المنصهر"), 3, 2),
        Question("n2_23", Subject.SCIENCE, Semester.SECOND, "كيف يؤثر حجم الحبيبات في معدل ذوبان المادة؟", listOf("كلما زاد حجم الحبيبات قل معدل الذوبان", "لا يؤثر حجم الحبيبات", "كلما قل الحجم قل معدل الذوبان", "كلما زاد الحجم زاد معدل الذوبان"), 0, 3),
        Question("n2_24", Subject.SCIENCE, Semester.SECOND, "الطاقة التي تظهر في المعادلة الكيميائية مع النواتج فقط توضح حدوث:", listOf("تفاعل ماص للحرارة", "تفاعل صناعي", "تفاعل طارد للحرارة", "طاقة التنشيط"), 2, 0),
        Question("n2_25", Subject.SCIENCE, Semester.SECOND, "أيهما أكثر طاقة في السلسلة الغذائية: نبات - فأر الحقل - أفعى - صقر؟", listOf("الأفعى", "فأر الحقل", "النبات", "الصقر"), 2, 1),
        Question("n2_27", Subject.SCIENCE, Semester.SECOND, "ما سبب عدم قدرة الإنسان على هضم السيليلوز؟", listOf("عدم وجود هرمونات متخصصة", "عدم وجود أحماض أمينية", "عدم وجود أنزيمات متخصصة", "عدم وجود أحماض دهنية"), 2, 0),
        Question("n2_28", Subject.SCIENCE, Semester.SECOND, "عند قيام الحيوانات بأنشطة كثيرة تزيد كمية الدم المضخ بالشرايين، ما السبب؟", listOf("الإرهاق", "زيادة سرعة نبضات القلب", "زيادة معدل الأيض", "انخفاض ضربات القلب"), 1, 2),
        Question("n2_29", Subject.SCIENCE, Semester.SECOND, "تضع الأسماك ملايين البيوض سنوياً، لماذا لا تمتلئ البحيرة بالأسماك؟", listOf("العديد من البيوض لم تخصب", "تحتاج إلى عناية", "عدم مناسبة درجة الحرارة", "تلوث البحيرة"), 0, 2),
        Question("n2_30", Subject.SCIENCE, Semester.SECOND, "ما السبب الرئيسي لكون النباتات الوعائية أطول من النباتات اللاوعائية؟", listOf("وجود أنسجة داعمة وناقلة", "وجود بذور", "وجود أزهار", "وجود أوراق"), 0, 1),

        // ==================== النموذج الثالث (THIRD) ====================
        Question("n3_01", Subject.SCIENCE, Semester.THIRD, "ما سبب تكون براكين جزر هاواي؟", listOf("منطقة الانهدام", "البقعة الساخنة", "حدود الصفيحة", "الصدع"), 1, 2),
        Question("n3_02", Subject.SCIENCE, Semester.THIRD, "في أي الأنابيب يكون السائل أكثر لزوجة؟", listOf("قوة التماسك صغيرة جداً", "قوة التماسك ضعيفة", "قوة التماسك متوسطة", "قوة التماسك كبيرة"), 3, 2),
        Question("n3_03", Subject.SCIENCE, Semester.THIRD, "ماذا يتكون عندما تذوب كمية قليلة من غاز في كمية أكبر من غاز آخر؟", listOf("المحاليل السائلة", "المحاليل الغازية", "المحاليل الصلبة", "المخاليط الصلبة"), 1, 3),
        Question("n3_04", Subject.SCIENCE, Semester.THIRD, "ما الجسيمات سالبة الشحنة التي تدور حول النواة؟", listOf("البروتونات", "النيوترونات", "الإلكترونات", "العدد الذري"), 2, 0),
        Question("n3_05", Subject.SCIENCE, Semester.THIRD, "من بين الأمراض التالية، ما المرض الذي يسببه فيروس؟", listOf("الإنفلونزا", "السُل", "التيفوئيد", "التهاب الحلق البكتيري"), 0, 1),
        Question("n3_06", Subject.SCIENCE, Semester.THIRD, "ما الغدة التي تسيطر على معظم النشاطات الحيوية في الجسم؟", listOf("الدرقية", "النخامية", "الكظرية", "البنكرياس"), 1, 0),
        Question("n3_08", Subject.SCIENCE, Semester.THIRD, "مادتان فلزيتان درجة حرارتهما مختلفة وُضعتا فوق بعضهما، ما اتجاه انتقال الحرارة؟", listOf("من الأعلى إلى الأقل", "من الأقل إلى الأعلى", "لا تنتقل الحرارة", "كل مادة تزداد حرارتها"), 0, 1),
        Question("n3_10", Subject.SCIENCE, Semester.THIRD, "حدد قوى الفعل ورد الفعل عند إطلاق رصاصة من بندقية:", listOf("إطلاق الرصاصة والمسافة التي تقطعها", "إطلاق الرصاصة وصوت الرصاصة", "إطلاق الرصاصة وحركة البندقية للأمام", "إطلاق الرصاصة وارتداد البندقية للخلف"), 3, 2),
        Question("n3_12", Subject.SCIENCE, Semester.THIRD, "ما المادة التي تمثلها الصيغة الكيميائية NaCl؟", listOf("كلوريد الصوديوم", "كلوريد الكالسيوم", "فلوريد الصوديوم", "يوديد الصوديوم"), 0, 2),
        Question("n3_13", Subject.SCIENCE, Semester.THIRD, "رجل فصيلة دمه A وأم فصيلتها B أنجبا طفلاً فصيلته O، أي الوالدين يمكنه التبرع له؟", listOf("كلا الأبوين يستطيع التبرع", "لا يستطيع كلا الأبوين التبرع", "الأب فقط", "الأم فقط"), 1, 2),
        Question("n3_14", Subject.SCIENCE, Semester.THIRD, "أي التراكيب التالية يعمل كعضو تنفسي لجنين الإنسان؟", listOf("الغشاء الرحمي", "الحبل السري", "المشيمة", "السائل الأمنيوني"), 2, 1),
        Question("n3_15", Subject.SCIENCE, Semester.THIRD, "أي الأعضاء التالية يتم فيها امتصاص معظم الماء في الجهاز الهضمي؟", listOf("الكبد", "الأمعاء الدقيقة", "البلعوم", "الأمعاء الغليظة"), 3, 1),
        Question("n3_16", Subject.SCIENCE, Semester.THIRD, "بماذا تمتاز الكائنات المنتجة عن المستهلكة؟", listOf("تصنع غذاءها بنفسها", "تعتمد على غيرها", "تتطفل", "تترمم"), 0, 1),
        Question("n3_17", Subject.SCIENCE, Semester.THIRD, "تكتسب صخور كوكب المريخ اللون الأحمر بسبب وجود:", listOf("أكاسيد الحديد", "النحاس", "البوتاسيوم", "غاز الكلور"), 0, 1),
        Question("n3_18", Subject.SCIENCE, Semester.THIRD, "سبب استخدام أسلاك النحاس في التمديدات الكهربائية لأنه:", listOf("ترتفع حرارته بسرعة", "عازل لا يوصل الشحنات", "لا يسخن كثيراً عند مرور تيار فيه", "لا يصدأ بسهولة"), 2, 3),
        Question("n3_19", Subject.SCIENCE, Semester.THIRD, "أي مما يلي لا يعمل على زيادة قوة المغناطيس الكهربائي؟", listOf("زيادة عدد الحلقات", "وضع قضيب حديد بالمركز", "زيادة المقاومة", "زيادة التيار الكهربائي"), 2, 0),
        Question("n3_20", Subject.SCIENCE, Semester.THIRD, "لماذا نستطيع ضغط الهواء المحصور في حقنة طبية؟", listOf("الفراغات بين جزيئات الغاز أكبر من السائل", "الفراغات بين جزيئات الغاز أقل", "حجم جزيئات الغاز أكبر", "سرعة السائل أكبر من الغاز"), 0, 2),
        Question("n3_22", Subject.SCIENCE, Semester.THIRD, "ماذا يطلق على التغيرات التي تحدث للماء في القطب المتجمد الشمالي؟", listOf("الكيميائية", "الفيزيائية", "الحيوية", "القلوية"), 1, 0),
        Question("n3_23", Subject.SCIENCE, Semester.THIRD, "يستوعب الشاي الساخن سكراً ذائباً أكثر من المثلج، ما السبب؟", listOf("زيادة درجة الحرارة تزيد الذوبانية", "تقليل الحرارة يزيد الذوبانية", "زيادة الحرارة تقلل الذوبانية", "لا علاقة للحرارة"), 0, 2),
        Question("n3_24", Subject.SCIENCE, Semester.THIRD, "في التفاعلات الطاردة للحرارة تكون طاقة الروابط الكيميائية في النواتج:", listOf("أقل منها في المتفاعلات", "أعلى منها في المتفاعلات", "أقل استقراراً", "لا تتغير طاقتها"), 0, 1),
        Question("n3_25", Subject.SCIENCE, Semester.THIRD, "إذا أزيلت المحللات من نظام بيئي محدد ماذا سيحدث؟", listOf("تتراكم الفضلات", "تتناقص الفضلات", "يُصنع الغذاء", "يُستهلك الغذاء"), 0, 1),
        Question("n3_26", Subject.SCIENCE, Semester.THIRD, "ما الأثر المترتب على دخول كائن جديد إلى بيئة جديدة؟", listOf("تنافس", "افتراس فقط", "تطفل فقط", "تعايش فقط"), 0, 1),
        Question("n3_27", Subject.SCIENCE, Semester.THIRD, "ما الدور الذي تشترك فيه المواد (الفسفور - الكالسيوم - فيتامين د)؟", listOf("صحة العظام والأسنان", "بناء البروتين", "تكوين خلايا الدم الحمراء", "بناء الجلد"), 0, 1),
        Question("n3_28", Subject.SCIENCE, Semester.THIRD, "لماذا لا توجد الثعابين في القارة القطبية الجنوبية؟", listOf("زيادة عملية الأيض", "لا يوجد غذاء", "تستهلك المزيد من الغذاء", "لا تستطيع أن تحتفظ بحرارة أجسامها"), 3, 1),
        Question("n3_29", Subject.SCIENCE, Semester.THIRD, "إلى ماذا يرجع قلة الغطاء النباتي في البيئة الصحراوية؟", listOf("الجفاف", "كثرة الحيوانات", "انخفاض الحرارة", "الرطوبة"), 0, 2),
        Question("n3_30", Subject.SCIENCE, Semester.THIRD, "ما الأسباب لعدم نمو النباتات الواقعة تحت الأشجار الكثيفة؟", listOf("قلة الأملاح", "قلة الضوء", "عدم القدرة على التنفس", "عدم القدرة على إنتاج البذور"), 1, 0),

        // ==================== النموذج الرابع والخامس (FIRST/SECOND/THIRD MIX) ====================
        Question("n4_01", Subject.SCIENCE, Semester.FIRST, "تسمى النقطة على سطح الأرض التي تقع فوق بؤرة الزلزال مباشرة:", listOf("مركز الزلزال", "الصدع", "المركز السطحي", "البؤرة"), 2, 0),
        Question("n4_02", Subject.SCIENCE, Semester.FIRST, "الخاصية المشتركة بين الحالتين السائلة والغازية:", listOf("الحجم غير ثابت", "البعد بين الجزيئات صغير جداً", "قوة التماسك كبيرة جداً", "تأخذ شكل الإناء الموضوعة فيه"), 3, 0),
        Question("n4_03", Subject.SCIENCE, Semester.FIRST, "أيّاً من المواد التالية يعد محلولاً؟", listOf("السبيكة", "ملح الطعام النقي", "مسحوق الطباشير", "برادة الحديد"), 0, 1),
        Question("n4_04", Subject.SCIENCE, Semester.FIRST, "أين تقع النواة في الذرة؟", listOf("خلف الذرة", "مركز الذرة", "أطراف الذرة", "خارج الذرة"), 1, 2),
        Question("n4_05", Subject.SCIENCE, Semester.FIRST, "أيّاً مما يلي لا يعد من فوائد البكتيريا؟", listOf("إنتاج الطاقة", "إنتاج الماء", "صناعات غذائية", "صناعات دوائية"), 1, 0),
        Question("n4_06", Subject.SCIENCE, Semester.FIRST, "أي الغدد التالية توجد في العنق؟", listOf("الصنوبرية", "الدرقية", "الكظرية", "البنكرياس"), 1, 0),
        Question("n4_07", Subject.SCIENCE, Semester.FIRST, "يتفاعل ضوء الشمس مع غازات احتراق الوقود مسبباً تكوّن:", listOf("ثقب الأوزون", "الضباب الدخاني", "المطر الحمضي", "الأشعة فوق البنفسجية"), 1, 2),
        Question("n4_08", Subject.SCIENCE, Semester.FIRST, "أي التحولات التالية تحول من طاقة كيميائية إلى حركية؟", listOf("التمثيل الضوئي", "اشتعال شمعة", "سقوط كرة من برج", "عدّاء قطع مسافة 100م"), 3, 1),
        Question("n4_09", Subject.SCIENCE, Semester.FIRST, "سلّطت هند ضوء ليزر على مرآة بزاوية سقوط 30°، فإن زاوية الانعكاس تساوي:", listOf("30°", "40°", "50°", "60°"), 0, 3),
        Question("n4_10", Subject.SCIENCE, Semester.FIRST, "أي القوانين يفسر اندفاع خرطوم الماء للخلف عند فتحه؟", listOf("قانون نيوتن الأول", "قانون نيوتن الثاني", "قانون نيوتن الثالث", "قانون الجذب العام"), 2, 0),
        Question("n4_11", Subject.SCIENCE, Semester.FIRST, "أي المخاليط التالية يعد مخلوطاً متجانساً؟", listOf("السلطة", "خضار مشكلة", "بيتزا", "عصير"), 3, 0),
        Question("n4_12", Subject.SCIENCE, Semester.FIRST, "ما الصيغة الكيميائية الصحيحة لجزيء الماء؟", listOf("H2O2", "H2O", "HO", "HO2"), 1, 0),
        Question("n4_14", Subject.SCIENCE, Semester.SECOND, "عند وجود الخصيتين داخل تجويف بطن الذكر، ماذا سيحدث؟", listOf("لا يحدث شيء", "يصبح عقيماً", "تزداد الحيوانات المنوية", "تنخفض درجة الحرارة"), 1, 2),
        Question("n4_15", Subject.SCIENCE, Semester.SECOND, "ماذا ينتج عند توقف الميتوكندريا عن العمل في الخلايا؟", listOf("يزداد الحجم", "تموت الخلية", "لا تتأثر", "تعوض ما فقدته"), 1, 2),
        Question("n4_16", Subject.SCIENCE, Semester.SECOND, "ما العملية المرتبطة بوجود صبغة الكلوروفيل الخضراء؟", listOf("التنفس الخلوي", "البناء الضوئي", "النتح", "النقل النشط"), 1, 0),
        Question("n4_17", Subject.SCIENCE, Semester.SECOND, "ما سبب ارتفاع درجة حرارة الزهرة عن عطارد؟", listOf("قلة امتصاص الضوء", "ارتفاع نسبة ثاني أكسيد الكربون بالغلاف الجوي", "طول مدة دوران الزهرة", "قلة سقوط الأشعة على عطارد"), 1, 2),
        Question("n4_18", Subject.SCIENCE, Semester.SECOND, "مجفف الشعر يستهلك 1000 واط مقارنة بالحاسوب 350 واط، ما السبب؟", listOf("لأن مقاومته قليلة فيسري تيار كبير", "لأن مقاومته عالية جداً", "لأنه يحتاج لتيار كهربائي كبير كي يعمل", "لأنه موصول على التوالي"), 2, 0),
        Question("n4_19", Subject.SCIENCE, Semester.SECOND, "لصنع مغناطيس كهربائي قوي لنقل قطعة حديد ثقيلة يجب أن يكون:", listOf("عدد لفاته كبيرة وتيار صغير", "عدد لفاته كبيرة وتيار كبير", "عدد لفاته قليلة وتيار كبير", "عدد لفاته قليلة وتيار قليل"), 1, 0),
        Question("n4_21", Subject.SCIENCE, Semester.SECOND, "يُعد الدم أكثر لزوجة من الماء النقي بسبب:", listOf("المواد الذائبة في الدم كالبروتينات", "ترتيب جزيئات الماء", "درجة حرارة الماء أعلى", "سرعة جزيئات الدم أسرع"), 0, 1),
        Question("n4_22", Subject.SCIENCE, Semester.SECOND, "ما التفاعلات التي تنتج عنها الأدوية والألياف الصناعية والأسمدة؟", listOf("نووية", "كيميائية", "فيزيائية", "حيوية"), 1, 2),
        Question("n4_25", Subject.SCIENCE, Semester.SECOND, "ما نوع التحول الذي يحدث في عفن الخبز؟", listOf("تحول حركي", "تحول كيميائي", "تحول ضوئي", "تحول كامن"), 1, 3),
        Question("n4_26", Subject.SCIENCE, Semester.SECOND, "عند قتل الثعابين في حقل زراعي، ما الجماعة الحيوية التي تتزايد؟", listOf("المحاصيل الزراعية", "فئران الحقل", "الطيور المهاجرة", "جماعة الأبقار"), 1, 0),
        Question("n4_27", Subject.SCIENCE, Semester.SECOND, "يشعر محمد بصعوبة في التنفس سريعاً أثناء اللعب بالكرة، ما السبب المحتمل؟", listOf("نقص الحديد", "نقص الكالسيوم", "نقص الفسفور", "نقص البوتاسيوم"), 0, 1),
        Question("n4_28", Subject.SCIENCE, Semester.SECOND, "ماذا تستفيد اللاسعات من صفة التماثل الشعاعي؟", listOf("الحصول على الغذاء", "التكاثر", "الحصول على الماء", "زيادة معدل النمو"), 0, 3),
        Question("n4_29", Subject.SCIENCE, Semester.SECOND, "ماذا قد يحدث لنبات يعيش في مناطق باردة عند زراعته في الصحراء؟", listOf("لا ينمو في هذه البيئة", "ينمو بشكل أسرع", "يستهلك القليل من الماء", "لا يؤثر اختلاف البيئة"), 0, 2),
        Question("n4_30", Subject.SCIENCE, Semester.SECOND, "ما سبب نمو الحزازيات في المناطق الرطبة أكثر من غيرها؟", listOf("وجود نسيج وعائي", "عدم وجود نسيج وعائي", "لأنها نباتات عشبية", "وجود جذور عميقة"), 1, 0),

        Question("n5_01", Subject.SCIENCE, Semester.THIRD, "ما المخاطر التي يمكن تفاديها عند إغلاق الغاز أثناء الزلزال؟", listOf("التصدع", "التمزق", "اندلاع النيران", "انهيار المبنى"), 2, 3),
        Question("n5_03", Subject.SCIENCE, Semester.THIRD, "إلى أي المحاليل يُصنّف الفولاذ المقاوم للصدأ (ستانلس ستيل)؟", listOf("محلول ممزوج من مواد صلبة", "صلبة وسائلة", "غازية وسائلة", "صلبة وغازية"), 0, 1),
        Question("n5_04", Subject.SCIENCE, Semester.THIRD, "ما الحد الأقصى لعدد الإلكترونات في المستوى الرئيسي الثالث M؟", listOf("14", "16", "18", "20"), 2, 1),
        Question("n5_05", Subject.SCIENCE, Semester.THIRD, "أي الخلايا تهاجم مسببات المرض في الجسم؟", listOf("كريات الدم الحمراء", "الصفائح الدموية", "الخلايا العضلية", "كريات الدم البيضاء"), 3, 0),
        Question("n5_06", Subject.SCIENCE, Semester.THIRD, "أيّاً من الأعضاء التالية يُعد من الأعضاء الملحقة بالجهاز الهضمي؟", listOf("الكبد", "المعدة", "المريء", "الأمعاء الغليظة"), 0, 1),
        Question("n5_07", Subject.SCIENCE, Semester.THIRD, "يُنصح بأن يتم الشواء في فناء المنزل لمنع انتشار غاز:", listOf("CO", "CO2", "O2", "O3"), 0, 1),
        Question("n5_08", Subject.SCIENCE, Semester.THIRD, "قذف لاعب كرة للأعلى ثم سقطت، ما تحولات الطاقة فيها من انطلاقها لوصولها للأرض؟", listOf("حركية ← وضع", "وضع ← حرارية ← وضع", "حركية ← وضع ← حركية", "وضع ← حركية ← وضع"), 2, 0),
        Question("n5_10", Subject.SCIENCE, Semester.THIRD, "أي القوانين تمثل حركة الطيور أثناء تحليقها؟", listOf("نيوتن الأول", "نيوتن الثاني", "نيوتن الثالث", "الجذب العام"), 2, 1),
        Question("n5_11", Subject.SCIENCE, Semester.THIRD, "ما العنصر الذي يُستخدم في أجهزة قياس الضغط والحرارة؟", listOf("الزنك", "الزئبق", "الحديد", "الكالسيوم"), 1, 0),
        Question("n5_12", Subject.SCIENCE, Semester.THIRD, "مم يتكون المركب الذي تشير إليه الصيغة NH3؟", listOf("ذرة نيتروجين وذرتين هيدروجين", "ذرة نيتروجين وذرة هيدروجين", "ذرتين نيتروجين وثلاث هيدروجين", "ذرة نيتروجين وثلاث ذرات هيدروجين"), 3, 0),
        Question("n5_13", Subject.SCIENCE, Semester.THIRD, "كيف يمكن لشخصين بدون غمازات أن ينجبا طفلاً بغمازات؟", listOf("صفة متنحية في الأب فقط", "صفة سائدة نقية في الأم", "صفة متنحية في الأم فقط", "كلا الأبوين يحمل الصفة المتنحية"), 3, 0),
        Question("n5_15", Subject.SCIENCE, Semester.THIRD, "أي العمليات التالية تتم في الحويصلات الهوائية؟", listOf("تبادل الغازات", "امتصاص الطعام", "ترشيح البول", "هضم الطعام"), 0, 2),
        Question("n5_16", Subject.SCIENCE, Semester.THIRD, "ما السبب في قلة الحشائش في الغابات المتشابكة الكثيفة؟", listOf("قلة الماء", "قلة الضوء الذي يصل إليها", "قلة الأملاح", "الاحتطاب الجائر"), 1, 0),
        Question("n5_17", Subject.SCIENCE, Semester.THIRD, "ما سبب تغير شكل القمر بصورة منتظمة في كل شهر؟", listOf("الأرض تدور حول محورها", "القمر يدور حول محوره", "القمر يدور حول الأرض", "السحاب يغطي القمر"), 2, 1),
        Question("n5_18", Subject.SCIENCE, Semester.THIRD, "في التوصيل على التوازي، كيف يعتمد توهج كل مصباح على العدد الكلي للمصابيح؟", listOf("يقل التوهج", "يتناقص تدريجياً", "يزداد التوهج", "لا يتغير توهج أي مصباح"), 3, 0),
        Question("n5_19", Subject.SCIENCE, Semester.THIRD, "تسمى الدائرة الكهربائية التي لها مجال مغناطيسي:", listOf("المغناطيس الكهربائي", "المولد الكهربائي", "الكهرباء الساكنة", "الرفع المغناطيسي"), 0, 1),
        Question("n5_22", Subject.SCIENCE, Semester.THIRD, "عند إضافة كلوريد الباريوم إلى كبريتات الصوديوم تحوّل اللون إلى الأبيض، ما نوع التغير؟", listOf("تغير كيميائي", "تغير حيوكيميائي", "تغير حيوي", "تغير فيزيائي"), 0, 3),
        Question("n5_24", Subject.SCIENCE, Semester.THIRD, "ظاهرة البرق قد تسبب حرائق الغابات، ما سبب انتشار الحريق؟", listOf("زيادة CO2", "تثبيت النيتروجين", "امتصاص الأشجار للحرارة", "تحرر الطاقة الحرارية من التفاعل"), 3, 2),
        Question("n5_25", Subject.SCIENCE, Semester.THIRD, "سمكة ترشد الروبيان الأعمى والروبيان يحفر غاراً تختبئ فيه السمكة، ما نوع العلاقة؟", listOf("تنافس", "تعايش", "تطفل", "تكافل"), 3, 1),
        Question("n5_26", Subject.SCIENCE, Semester.THIRD, "حسب السعرات (جزر 31، قرنبيط 12، باذنجان 13، ملفوف 8، بامية 25)، أيهما أعلى سعرات؟", listOf("الجزر + الملفوف", "الباذنجان + القرنبيط", "البامية + الباذنجان", "الجزر + البامية"), 3, 0),
        Question("n5_27", Subject.SCIENCE, Semester.THIRD, "لماذا تعد المستنقعات والبرك نظاماً بيئياً مفضلاً لنمو الطحالب؟", listOf("لعدم توفر أملاح", "لتوفر الماء فقط", "لتوفر المواد الضرورية لنموها", "لعدم وجود أسماك"), 2, 1),
        Question("n5_28", Subject.SCIENCE, Semester.THIRD, "ماذا يحدث إذا أُتلفت مادة الكيوتكل الشمعية لنبات يعيش على اليابسة؟", listOf("تزهر", "يزداد طولها", "يذبل ويموت", "لا يتأثر"), 2, 3),
        Question("n5_30", Subject.SCIENCE, Semester.THIRD, "ما العوامل التي تساعد حيوان الإسفنج على التغذية بالتصفية؟", listOf("عدم وجود أجهزة متخصصة", "سهولة التنقل", "يتكاثر بالتجدد", "ثابت في مكانه"), 3, 0),
    )

    private val otherSubjectQuestions: List<Question> = listOf(
        // === التوحيد (Tawheed) ===
        Question("tw1", Subject.TAWHEED, Semester.FIRST, "أول واجب على المكلفين هو:", listOf("توحيد الله", "الصدقة", "الصوم", "الحج"), 0, 2),
        Question("tw2", Subject.TAWHEED, Semester.FIRST, "عدد أركان الإسلام هو:", listOf("4 أركان", "5 أركان", "6 أركان", "7 أركان"), 1, 2),
        Question("tw3", Subject.TAWHEED, Semester.FIRST, "معنى لا إله إلا الله:", listOf("لا خالق إلا الله", "لا معبود بحق إلا الله", "لا رازق إلا الله", "لا ملك إلا الله"), 1, 0),
        Question("tw4", Subject.TAWHEED, Semester.SECOND, "توحيد الربوبية هو إفراد الله بـ:", listOf("أفعاله كالخلق والرزق", "الدعاء والخشوع", "الصلاة فقط", "الزكاة"), 0, 1),
        Question("tw5", Subject.TAWHEED, Semester.SECOND, "عدد أركان الإيمان هو:", listOf("5 أركان", "6 أركان", "4 أركان", "3 أركان"), 1, 0),
        Question("tw6", Subject.TAWHEED, Semester.SECOND, "توحيد الألوهية هو إفراد الله بـ:", listOf("العبادة", "السفر", "العمل الدنيوي", "المال"), 0, 2),
        Question("tw7", Subject.TAWHEED, Semester.THIRD, "الإحسان أن تعبد الله كأنك:", listOf("تسمعه", "تراه", "تطلبه", "تخشاه فقط"), 1, 3),
        Question("tw8", Subject.TAWHEED, Semester.THIRD, "أعظم الذنوب على الإطلاق هو:", listOf("الكذب", "الشرك بالله", "البخل", "الغضب"), 1, 0),
        Question("tw9", Subject.TAWHEED, Semester.THIRD, "من شروط لا إله إلا الله:", listOf("السرعة", "العلم واليقين", "المال", "الشهرة"), 1, 0),

        // === التفسير (Tafseer) ===
        Question("tf1", Subject.TAFSEER, Semester.FIRST, "السورة التي تسمى أم الكتاب هي:", listOf("الفاتحة", "الإخلاص", "الكوثر", "الناس"), 0, 1),
        Question("tf2", Subject.TAFSEER, Semester.FIRST, "معنى (الصمد) في سورة الإخلاص:", listOf("السيد الذي يقصد في الحوائج", "القوي السريع", "العظيم المنيع", "الغني فقط"), 0, 3),
        Question("tf3", Subject.TAFSEER, Semester.FIRST, "معنى (الكوثر) في سورة الكوثر:", listOf("الخير الكثير ونهر في الجنة", "البحر الواسع", "الجبل العالي", "النجم المضيء"), 0, 1),
        Question("tf4", Subject.TAFSEER, Semester.SECOND, "معنى (الفلق) في سورة الفلق:", listOf("الصبح", "الليل", "السحاب", "المطر"), 0, 1),
        Question("tf5", Subject.TAFSEER, Semester.SECOND, "معنى (غاسق إذا وقب):", listOf("الليل إذا أظلم ودخل", "النهر إذا فاض", "البرق إذا لمع", "الريح إذا هبت"), 0, 2),
        Question("tf6", Subject.TAFSEER, Semester.SECOND, "أقصر سورة في القرآن الكريم هي:", listOf("الكوثر", "العصر", "الإخلاص", "الفيل"), 0, 2),
        Question("tf7", Subject.TAFSEER, Semester.THIRD, "تعدل سورة الإخلاص في الأجر:", listOf("ربع القرآن", "ثلث القرآن", "نصف القرآن", "عشر القرآن"), 1, 2),
        Question("tf8", Subject.TAFSEER, Semester.THIRD, "في سورة العصر أقسم الله تعالى بـ:", listOf("الزمان", "الشمس", "القمر", "الفجر"), 0, 1),
        Question("tf9", Subject.TAFSEER, Semester.THIRD, "معنى (تبت يدا أبي لهب):", listOf("خسرت وهلكت", "قويت وعلت", "نامت", "رجعت"), 0, 3),

        // === الحديث (Hadith) ===
        Question("hd1", Subject.HADITH, Semester.FIRST, "إنما الأعمال بـ:", listOf("النيات", "الأموال", "الأقوال فقط", "الأشكال"), 0, 2),
        Question("hd2", Subject.HADITH, Semester.FIRST, "الكلمة الطيبة:", listOf("صدقة", "واجبة فقط", "لعب", "راحة"), 0, 1),
        Question("hd3", Subject.HADITH, Semester.FIRST, "تبسمك في وجه أخيك لك:", listOf("صدقة", "مجاملة", "حظ", "عادة"), 0, 1),
        Question("hd4", Subject.HADITH, Semester.SECOND, "خيركم من تعلم القرآن و:", listOf("حفظه فقط", "علّمه", "كتبه", "سمعه"), 1, 0),
        Question("hd5", Subject.HADITH, Semester.SECOND, "الحياء شعبة من:", listOf("الإيمان", "الأدب فقط", "الصبر", "الشجاعة"), 0, 1),
        Question("hd6", Subject.HADITH, Semester.SECOND, "أحب الأعمال إلى الله أدومها وإن:", listOf("كبر", "قلّ", "صعب", "طال"), 1, 3),
        Question("hd7", Subject.HADITH, Semester.THIRD, "من سلك طريقاً يلتمس فيه علماً سهّل الله له طريقاً إلى:", listOf("الرزق", "الجنة", "النصر", "السعادة فقط"), 1, 3),
        Question("hd8", Subject.HADITH, Semester.THIRD, "المؤمن للمؤمن كالبنيان:", listOf("يرتفع بعضه", "يشد بعضه بعضاً", "يتسابق", "يتفرق"), 1, 0),
        Question("hd9", Subject.HADITH, Semester.THIRD, "الدين:", listOf("النصيحة", "الكثرة", "الشهرة", "القوة فقط"), 0, 2),

        // === الرياضيات (Math) ===
        Question("mt1", Subject.MATH, Semester.FIRST, "ناتج: 12 × 8 = ؟", listOf("86", "96", "104", "88"), 1, 3),
        Question("mt2", Subject.MATH, Semester.FIRST, "قيمة س في المعادلة: 2س + 4 = 14", listOf("4", "5", "6", "7"), 1, 2),
        Question("mt3", Subject.MATH, Semester.FIRST, "مجموع زوايا المثلث يساوي:", listOf("90°", "180°", "270°", "360°"), 1, 3),
        Question("mt4", Subject.MATH, Semester.SECOND, "الجذر التربيعي للعدد 144 هو:", listOf("10", "11", "12", "14"), 2, 1),
        Question("mt5", Subject.MATH, Semester.SECOND, "مساحة مستطيل طوله 9 وعرضه 6:", listOf("30", "45", "54", "63"), 2, 1),
        Question("mt6", Subject.MATH, Semester.SECOND, "ناتج: 25% من 200 يساوي:", listOf("25", "40", "50", "75"), 2, 1),
        Question("mt7", Subject.MATH, Semester.THIRD, "العدد الأولي من بين الأعداد التالية:", listOf("9", "15", "17", "21"), 2, 0),
        Question("mt8", Subject.MATH, Semester.THIRD, "ناتج: 7² − 9 =", listOf("36", "40", "42", "49"), 1, 2),
        Question("mt9", Subject.MATH, Semester.THIRD, "محيط مربع طول ضلعه 7 سم:", listOf("14 سم", "21 سم", "28 سم", "49 سم"), 2, 1),

        // === الإنجليزي (English) ===
        Question("en1", Subject.ENGLISH, Semester.FIRST, "ما معنى كلمة (Victory)؟", listOf("هزيمة", "انتصار", "خريطة", "سرعة"), 1, 3),
        Question("en2", Subject.ENGLISH, Semester.FIRST, "جمع كلمة (Shield) باللغة الإنجليزية:", listOf("Shields", "Shieldes", "Shielding", "Shild"), 0, 1),
        Question("en3", Subject.ENGLISH, Semester.FIRST, "أكمل الجملة: She ___ to school every day.", listOf("go", "goes", "going", "gone"), 1, 0),
        Question("en4", Subject.ENGLISH, Semester.SECOND, "عكس كلمة (Fast) هو:", listOf("Big", "Slow", "High", "Strong"), 1, 0),
        Question("en5", Subject.ENGLISH, Semester.SECOND, "ما معنى كلمة (Lightning)؟", listOf("البرق", "المطر", "الرياح", "الثلج"), 0, 1),
        Question("en6", Subject.ENGLISH, Semester.SECOND, "الماضي من الفعل (Play):", listOf("Playing", "Played", "Plays", "Playd"), 1, 3),
        Question("en7", Subject.ENGLISH, Semester.THIRD, "ما معنى كلمة (Knowledge)؟", listOf("الشجاعة", "المعرفة", "السرعة", "القوة"), 1, 0),
        Question("en8", Subject.ENGLISH, Semester.THIRD, "أكمل: They ___ playing football now.", listOf("is", "are", "am", "be"), 1, 0),
        Question("en9", Subject.ENGLISH, Semester.THIRD, "عكس كلمة (Strong) هو:", listOf("Weak", "Tall", "Smart", "Brave"), 0, 2),
    )

    private val easyScienceQuestions: List<Question> = listOf(
        Question("es_01", Subject.SCIENCE, Semester.FIRST, "عند أي درجة مئوية يغلي الماء النقي؟", listOf("50°م", "100°م", "0°م", "20°م"), 1, 0),
        Question("es_02", Subject.SCIENCE, Semester.FIRST, "ما الغاز الذي تتنفسه الكائنات الحية وتحتاج إليه للحياة؟", listOf("الأكسجين", "النيتروجين", "الهيليوم", "الأرجون"), 0, 1),
        Question("es_03", Subject.SCIENCE, Semester.FIRST, "أي عضو يضخ الدم إلى جميع أجزاء الجسم؟", listOf("الرئة", "القلب", "المعدة", "الكبد"), 1, 0),
        Question("es_04", Subject.SCIENCE, Semester.FIRST, "ما المصدر الرئيسي للضوء والحرارة على كوكب الأرض؟", listOf("القمر", "النجوم البعيدة", "الشمس", "السحاب"), 2, 0),
        Question("es_05", Subject.SCIENCE, Semester.FIRST, "ماذا تسمى حالة الماء عندما يتجمد؟", listOf("سائلة", "غازية", "صلبة", "بلازما"), 2, 0),
        Question("es_06", Subject.SCIENCE, Semester.FIRST, "أي جزء من النبات يمتص الماء والأملاح من التربة؟", listOf("الجذور", "الأوراق", "الأزهار", "الثمار"), 0, 1),
        Question("es_07", Subject.SCIENCE, Semester.SECOND, "كم عدد كواكب المجموعة الشمسية؟", listOf("7 كواكب", "8 كواكب", "9 كواكب", "6 كواكب"), 1, 2),
        Question("es_08", Subject.SCIENCE, Semester.SECOND, "ماذا يصنع النبات خلال عملية البناء الضوئي باستخدام الشمس؟", listOf("الغذاء والأكسجين", "الملح والماء", "الحرارة فقط", "التراب"), 0, 1),
        Question("es_09", Subject.SCIENCE, Semester.SECOND, "أي مادة ينجذب إليها المغناطيس بقوة؟", listOf("الخشب", "البلاستيك", "الحديد", "الزجاج"), 2, 3),
        Question("es_10", Subject.SCIENCE, Semester.SECOND, "ماذا يحدث للماء عند تسخينه حتى الغليان؟", listOf("يتحول إلى ثلج", "يتحول إلى بخار", "يتجمد فوراً", "يبقى صلباً"), 1, 0),
        Question("es_11", Subject.SCIENCE, Semester.SECOND, "ما الذي يسبب الليل والنهار على الأرض؟", listOf("دوران الأرض حول محورها", "حركة السحاب", "سقوط المطر", "دوران المريخ"), 0, 1),
        Question("es_12", Subject.SCIENCE, Semester.THIRD, "أي حيوان يُعد من الثدييات؟", listOf("الحوت", "التمساح", "السمكة الذهبية", "الضفدع"), 0, 2),
        Question("es_13", Subject.SCIENCE, Semester.THIRD, "ما الوحدة التي نستخدمها لقياس طول قلم رصاص؟", listOf("السنتيمتر", "اللتر", "الدرجة المئوية", "الثانية"), 0, 1),
        Question("es_14", Subject.SCIENCE, Semester.THIRD, "أي من الأشياء التالية يوصّل الكهرباء؟", listOf("المطاط", "الخشب الجاف", "النحاس", "البلاستيك"), 2, 1),
        Question("es_15", Subject.SCIENCE, Semester.THIRD, "ما الذي يساعدنا على رؤية الأشياء من حولنا؟", listOf("الصوت", "الضوء", "الرياح", "الجاذبية"), 1, 0),
        Question("es_16", Subject.SCIENCE, Semester.THIRD, "ما الغاز الذي تمتصه النباتات لصنع غذائها؟", listOf("ثاني أكسيد الكربون", "الهيليوم", "الأرجون", "الهيدروجين"), 0, 1),
    )

    private val allQuestions: List<Question> = easyScienceQuestions + nafsScienceQuestions + otherSubjectQuestions

    fun nafsScienceCount(): Int = nafsScienceQuestions.size

    fun pickQuestion(
        subject: Subject,
        semester: Semester,
        excludeIds: Set<String> = emptySet(),
        difficulty: Difficulty = Difficulty.MEDIUM,
    ): Question {
        if (subject == Subject.SCIENCE) {
            val basePool = when (difficulty) {
                Difficulty.EASY -> {
                    val starter = easyScienceQuestions.filter { it.id !in excludeIds }
                    val simpleNafs = nafsScienceQuestions.filter { it.prompt.length <= 50 && it.id !in excludeIds }
                    (starter + simpleNafs).ifEmpty { easyScienceQuestions }
                }
                Difficulty.MEDIUM -> {
                    val exact = nafsScienceQuestions.filter { it.semester == semester && it.id !in excludeIds }
                    val anyNafs = nafsScienceQuestions.filter { it.id !in excludeIds }
                    exact.ifEmpty { anyNafs }.ifEmpty { nafsScienceQuestions }
                }
                Difficulty.HARD -> {
                    val tough = nafsScienceQuestions.filter {
                        (it.prompt.length >= 56 || it.id.startsWith("n4_") || it.id.startsWith("n5_")) && it.id !in excludeIds
                    }
                    tough.ifEmpty { nafsScienceQuestions.filter { it.id !in excludeIds } }.ifEmpty { nafsScienceQuestions }
                }
            }
            return basePool[Random.nextInt(basePool.size)]
        }

        val exactPool = allQuestions.filter {
            it.subject == subject && it.semester == semester && it.id !in excludeIds
        }
        val subjectPool = allQuestions.filter { it.subject == subject && it.id !in excludeIds }
        val fallbackPool = allQuestions.filter { it.subject == subject }
        val rawPool = when {
            exactPool.isNotEmpty() -> exactPool
            subjectPool.isNotEmpty() -> subjectPool
            else -> fallbackPool
        }
        val filtered = when (difficulty) {
            Difficulty.EASY -> rawPool.sortedBy { it.prompt.length }.take(maxOf(2, rawPool.size / 2 + 1))
            Difficulty.MEDIUM -> rawPool
            Difficulty.HARD -> rawPool.sortedByDescending { it.prompt.length }.take(maxOf(2, rawPool.size / 2 + 1))
        }
        return filtered[Random.nextInt(filtered.size)]
    }
}
