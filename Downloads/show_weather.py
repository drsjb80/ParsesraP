# import csv
# import pandas as pd
from datetime import datetime
# from pprint import pprint
import re
# import operator

def sort_by_datetime(line):
    return datetime.strptime('{0}{1}{2}'.format(*line[0:3]), '%Y%m%d')

def strip_out_first_line(line):
    strip_first_line = []
    for i in line:
        i = i.strip(' ')
        strip_first_line.append(i)
    return strip_first_line

def sort_by_yearmonthday(item):
    printing_okay = 1
    # if printing_okay == 1:
    #    print("sort_by_year_monthday", s)
    #    printing_okay += 1
    # print(item[0])
    # print(item[1])
    # print(item[2])
    # print(item[0] + item[1].rjust(2, "0") + item[2].rjust(2, "0"))
    sort_key = item[0] + item[1].rjust(2, "0") + item[2].rjust(2, "0")
    return sort_key


def sortedd_file(file_to_sort):
    item_print = 0
    rebuild_file_list = []
    with open(file_to_sort) as f:
        for line in f:
            if line[0] == " ":
                continue
            elif line.strip() == "":
                continue
            else:
                line_split = re.split('\s{2,}', line.strip())
                if item_print <= 15:
                    print("printing item", line_split)
                    item_print += 1

                rebuild_file_list.append(line_split)
                # print("printing line {} XXX", line_split)

        s = rebuild_file_list
        print ("ssss {} ", s[2])

        # lines = [map(float, s) for line in s]
        # lines = list(sorted(s, key=lambda word: list(map(int, s[0:3]))))

        lines = list(sorted(s, key=sort_by_yearmonthday))

        # reader = csv.reader(f, delimiter='\t')
#    pprint(sorted(reader, key=sort_by_datetime))
    # with open(file_to_sort) as f:
        # lines = [line.split(' ') for line in f]
        # sf = csv.reader(f, delim=delim)
        # item_print = 0
        # rebuild_file_list = []
        # s = []
        # list_for_sorted_file_entries = []
        # for item in f:
        #    if item[0] == " ":
        #        continue
        #    else:
        #        line_split = re.split('\s{2,}', item.strip())
        #        if item_print <= 75:
        #            print("printing item", line_split)
        #            item_print += 1

        #        rebuild_file_list.append(line_split)

        #s = rebuild_file_list
        #list_for_sorted_file_entries = sorted(s, key=sort_by_yearmonthday)
        # list_for_sorted_file_entries = sorted(s, key=operator.itemgetter(0, 1))

    return lines


        # df = pd.readlines(f, sep=' ', skipinitialspace=True, header=None)
        # df.sorted(df, key=lambda s: (s[0], s[1], s[2]))

        # df = pd.read_csv('f, sep=' ', skipinitialspace=True, header=None)
        # df.sort(columns=[0], inplace=True)
        # df.to_csv('sorted_csvdata.csv', header=None, index=None)


        # for row in sorted(sf, key=itemgetter(col)):
        #    yield row

# Use two input file parameters, both sorted in Year, Month, and Day order
# and merge the two together using the Year, Month, Day. Also, sanitize the
# data by removing non-leap records that are incorrectly showing as a Leap
# day, such as Feb 29, 1949 and resetting less than zero field values to
# zeros or blanks.
def main(weather_file_a, weather_file_b):
    # You thought there would be more didn't you? Nope. You have a blank canvas

    lines_sorted = sortedd_file(weather_file_b)
    print_item = 0
    for line in lines_sorted:
        if print_item <= 75:
        # print("printing item", line_split)
        #            item_print += 1
           print("print of line {} ", line)
           print_item += 1

    # sorted_file_list = sort_file(weather_file_b)
    # df = pd.read_csv(weather_file_b, sep=' ', skipinitialspace=True, header=None)
    # df.sort(columns=[0,1,2], inplace=True)
    # print("print file df", df)
    # df.to_csv('sorted_file.txt', header=None, index=None)

    #repeat_print = 0
    # print ("first index", sorted_file_list)

    # for line in sorted_file_list:
    # for items in sorted_file_list:
    #    if repeat_print <= 25:
    #        print ("printing file stuff", items)
    #        repeat_print += 1


if __name__ == '__main__':
    # Open up two input files and sort both of them in Year, Month, Day and pass
    # them into main to create a combined .csv file using the temperature file
    # as the main file and the precipitation file. The outputted .csv wil have
    # Year, Month, Day, temperature Max, temperature Min, precipitation, amount
    # of snow, and snow cover.

    file_a_weather = "boulder_temperature.txt"
    file_b_weather = "boulder_precipitation.txt"
    # open(file_a_weather, "r")
    # open(file_b_weather, "r")
    main(file_a_weather, file_b_weather)
    # file_a_weather.close()
    # file_b_weather.close()

