# Retain reflection attributes and Kotlin metadata required for runtime JSON mapping
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod
-keep class kotlin.Metadata { *; }

# Allow R8 to shrink, optimize, and obfuscate Anthropic and Google GenAI SDKs,
# keeping only the member accessors needed for serialization
-keepclassmembers class com.anthropic.models.** {
    public <init>(...);
    public <methods>;
}

-keepclassmembers class com.google.genai.types.** {
    public <init>(...);
    public <methods>;
}

# Jackson reflection support
-keepclassmembers class * {
    @com.fasterxml.jackson.annotation.* <fields>;
    @com.fasterxml.jackson.annotation.* <methods>;
}
-dontwarn com.fasterxml.jackson.**
-dontwarn javax.xml.stream.**
-dontwarn javax.xml.bind.**
-dontwarn **
