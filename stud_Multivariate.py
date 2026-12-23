import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns

# Load dataset
df = pd.read_csv("stud_data.csv")

print(df.head())

# Select numerical columns
numeric_data = df.select_dtypes(
    include="number"
)

# Calculate correlation
correlation = numeric_data.corr()

# Create heatmap
plt.figure(figsize=(10, 7)) 

sns.heatmap(
    correlation,
    annot=True,
    cmap="coolwarm",
    fmt=".2f"
)

plt.title("Student Performance Correlation Heatmap")

plt.show()

sns.pairplot(
    df,
    vars=[
        "Attendance",
        "Study_Hours",
        "Final_Marks"
    ],
    hue="Gender"
)

plt.suptitle(
    "Student Performance Pairplot",
    y=1.02
)

plt.show()

# Group data by gender
gender_analysis = df.groupby("Gender")[
    [
        "Attendance",
        "Study_Hours",
        "Assignment_Marks",
        "Internal_Marks",
        "Final_Marks"
    ]
].mean()

print(gender_analysis)

gender_analysis["Final_Marks"].plot(
    kind="bar",
    edgecolor="black"
)

plt.title("Average Final Marks by Gender")
plt.xlabel("Gender")
plt.ylabel("Average Final Marks")
plt.xticks(rotation=0)

plt.show()

plt.figure(figsize=(9, 6))

sns.scatterplot(
    data=df,
    x="Study_Hours",
    y="Final_Marks",
    size="Attendance",
    hue="Gender",
    sizes=(50, 500),
    alpha=0.7
)

plt.title(
    "Study Hours vs Final Marks vs Attendance"
)

plt.xlabel("Study Hours")
plt.ylabel("Final Marks")

plt.show()
