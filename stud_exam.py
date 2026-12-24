import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns

# Load CSV dataset
df = pd.read_csv("stud_data.csv")

print(df.head())

average_attendance = df["Attendance"].mean()

print("Average Attendance:", average_attendance, "%")

highest_marks = df["Assignment_Marks"].max()

print("Highest Assignment Marks:", highest_marks)

result = df[
    df["Assignment_Marks"] == 20
]

print(result[[
    "Student_ID",
    "Assignment_Marks"
]])

plt.hist(
    df["Study_Hours"],
    bins=5,
    edgecolor="black"
)

plt.title("Distribution of Study Hours")
plt.xlabel("Study Hours Per Day")
plt.ylabel("Number of Students")

plt.show()

# Calculate quartiles
Q1 = df["Internal_Marks"].quantile(0.25)

Q3 = df["Internal_Marks"].quantile(0.75)

# Calculate IQR
IQR = Q3 - Q1

# Calculate lower and upper limits
lower_limit = Q1 - 1.5 * IQR

upper_limit = Q3 + 1.5 * IQR

print("Q1:", Q1)
print("Q3:", Q3)
print("IQR:", IQR)

print("Lower Limit:", lower_limit)
print("Upper Limit:", upper_limit)

# Identify outliers
outliers = df[
    (df["Internal_Marks"] < lower_limit) |
    (df["Internal_Marks"] > upper_limit)
]

print("Outliers:")
print(outliers)

sns.boxplot(y=df["Internal_Marks"])

plt.title("Boxplot of Internal Marks")
plt.ylabel("Internal Marks")

plt.show()
