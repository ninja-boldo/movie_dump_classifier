#!/bin/bash

curl -o title.ratings.tsv.gz https://datasets.imdbws.com/title.ratings.tsv.gz # pull data from aws
curl -o title.akas.tsv.gz https://datasets.imdbws.com/title.akas.tsv.gz # pull data from aws

gzip -d title.ratings.tsv.gz # decompress data
gzip -d title.akas.tsv.gz # decompress data

rm title.ratings.tsv.gz # remove compressed data
rm title.akas.tsv.gz # remove compressed data