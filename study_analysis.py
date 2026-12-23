import pandas as pd

data = {
    'Student': ['S1','S2','S3','S4','S5','S6',
                'S7','S8','S9','S10','S11','S12'],
    'Study_Hours': [2,3,4,5,6,7,3,8,5,6,2,9],
    'Attendance': [65,70,75,80,85,90,68,95,78,82,60,98],
    'Previous_Marks': [55,60,65,70,75,80,58,88,68,72,50,92],
    'Final_Marks': [50,58,63,72,78,85,55,92,70,76,45,96]
}

df = pd.DataFrame(data)

print(df)
df.to_csv('student_performance.csv', index=False)


import matplotlib.pyplot as plt

# Statistical calculations
print("Mean:", df['Final_Marks'].mean())
print("Median:", df['Final_Marks'].median())
print("Mode:", df['Final_Marks'].mode()[0])
print("Variance:", df['Final_Marks'].var())
print("Standard Deviation:", df['Final_Marks'].std())

# Histogram
plt.hist(df['Final_Marks'], bins=5, edgecolor='black')
plt.xlabel('Final Marks')
plt.ylabel('Number of Students')
plt.title('Distribution of Final Marks')
plt.show()

# Boxplot
sns.boxplot(x=df['Final_Marks'])
plt.title('Final Marks Boxplot')
plt.show()
